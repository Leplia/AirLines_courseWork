package com.courcach.corsewww.Controllers.Client;

import com.courcach.Server.Services.ClassesForRequests.Airline;
import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.Server.Services.Client.ClientRequest;
import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import com.courcach.corsewww.Views.NotificationUtil;
import javafx.animation.PauseTransition;
import javafx.beans.Observable;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableSet;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FlightSearchController {

    @FXML
    private TableColumn<Flight, LocalTime> arrivalTimeColumn;

    @FXML
    private TableColumn<Flight, LocalDate> departureColumn;

    @FXML
    private ComboBox<String> departureComboBox;

    @FXML
    private DatePicker departureDatePicker;

    @FXML
    private TableColumn<Flight, LocalTime> departureTimeColumn;

    @FXML
    private TableColumn<Flight, String> destinationColumn;

    @FXML
    private ComboBox<String> destinationComboBox;

    @FXML
    private TableColumn<Flight, String> flightNumberColumn;

    @FXML
    private TableView<Flight> flightsTable;

    @FXML
    private Button handleBack;

    @FXML
    private Button handleSearchFlights;

    @FXML
    private Button handleBookTicket;

    @FXML
    private VBox notificationPane;

    @FXML
    private Label notificationLabel;

    @FXML
    private TableColumn<Flight, Integer> seatCountColumn;

    @FXML
    private TableColumn<Flight, Float> priceColumn;
    ConnectionToServer connection = Model.getInstance().getConnectionToServer();


    public void initialize() {
        configureComboBoxes();
        connection.sendObject(new ClientRequest("getAllFlights"));
        List<Flight> allFlights = (List<Flight>) connection.receiveObject();
        configureTable(allFlights);
        handleBack.setOnAction(event -> {
            Stage stage = (Stage) handleBack.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showMainUserMenu();
        });
        handleSearchFlights.setOnAction(event -> {
            Flight selectedFlight = new Flight();
            selectedFlight.setFrom_where(departureComboBox.getSelectionModel().getSelectedItem());
            selectedFlight.setTo_where(destinationComboBox.getSelectionModel().getSelectedItem());
            selectedFlight.setDeparture_date(departureDatePicker.getValue());
            if (departureComboBox.getSelectionModel().getSelectedItem() != null || departureComboBox.getSelectionModel().getSelectedItem() != null) {
                connection.sendObject(new ClientRequest("getSelectedFlights", selectedFlight));
                List<Flight> flights = (List<Flight>) connection.receiveObject();
                configureTable(flights);
            } else {
                showError();
            }
        });
        handleBookTicket.setOnAction(event -> {
            Flight selectedFlight = flightsTable.getSelectionModel().getSelectedItem();
            if (selectedFlight == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Пожалуйста, выберите рейс.");
                alert.showAndWait();
                return;
            }

            int availableSeats = selectedFlight.getSeats_number();
            if (availableSeats <= 0) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "На этом рейсе нет доступных мест.");
                alert.showAndWait();
                return;
            }

            Dialog<Integer> dialog = new Dialog<>();
            dialog.setTitle("Покупка билета");

            ButtonType confirmButton = new ButtonType("Купить", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(confirmButton, ButtonType.CANCEL);

            Label label = new Label("Количество мест (макс. " + availableSeats + "):");
            TextField seatCountField = new TextField();
            seatCountField.setPromptText("Введите число");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.add(label, 0, 0);
            grid.add(seatCountField, 1, 0);
            dialog.getDialogPane().setContent(grid);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == confirmButton) {
                    try {
                        int seats = Integer.parseInt(seatCountField.getText());
                        if (seats <= 0) {
                            throw new NumberFormatException();
                        }
                        if (seats > availableSeats) {
                            Alert error = new Alert(Alert.AlertType.ERROR, "Вы ввели количество, превышающее доступные места.");
                            error.showAndWait();
                            return null;
                        }
                        return seats;
                    } catch (NumberFormatException e) {
                        Alert error = new Alert(Alert.AlertType.ERROR, "Введите корректное положительное число.");
                        error.showAndWait();
                        return null;
                    }
                }
                return null;
            });

            Optional<Integer> result = dialog.showAndWait();
            result.ifPresent(seats -> {
                System.out.println("Покупка " + seats + " мест на рейс " + selectedFlight.getFrom_where() + " - " + selectedFlight.getTo_where());

                connection.sendObject(new ClientRequest("bookTicket", selectedFlight, seats, Model.getInstance().getCurrentUser()));
                selectedFlight.setSeats_number(availableSeats - seats);
                flightsTable.refresh();

                Alert success = new Alert(Alert.AlertType.INFORMATION, "Бронирование успешно.");
                success.showAndWait();
            });
        });
    }

        private void configureTable(List<Flight> flights) {
        flightsTable.getItems().clear();

        flightNumberColumn.setCellValueFactory(new PropertyValueFactory<>("flight_number"));
        departureColumn.setCellValueFactory(new PropertyValueFactory<>("from_where"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("to_where"));
        seatCountColumn.setCellValueFactory(new PropertyValueFactory<>("seats_number"));
        priceColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getAirline().getFlight_price()));

        departureTimeColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getDeparture_time()));

        departureTimeColumn.setCellFactory(column -> new TableCell<Flight, LocalTime>() {
            @Override
            protected void updateItem(LocalTime time, boolean empty) {
                super.updateItem(time, empty);
                if (empty || time == null) {
                    setText(null);
                } else {
                    Flight flight = getTableView().getItems().get(getIndex());
                    String formattedDateTime = flight.getDeparture_date().toString() + " " + time.toString();
                    setText(formattedDateTime);
                }
            }
        });

        arrivalTimeColumn.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getArrival_time()));

        arrivalTimeColumn.setCellFactory(column -> new TableCell<Flight, LocalTime>() {
            @Override
            protected void updateItem(LocalTime time, boolean empty) {
                super.updateItem(time, empty);
                if (empty || time == null) {
                    setText(null);
                } else {
                    Flight flight = getTableView().getItems().get(getIndex());
                    String formattedDateTime = flight.getArrival_date().toString() + " " + time.toString();
                    setText(formattedDateTime);
                }
            }
        });

        flightsTable.getItems().addAll(flights);
    }

    private void configureComboBoxes() {
        connection.sendObject(new ClientRequest("flightSearchData"));
        List<Flight> flights = (List<Flight>) connection.receiveObject();

        List<String> departure = new ArrayList<>();
        List<String> destination = new ArrayList<>();

        for (Flight flight : flights) {
            departure.add(flight.getFrom_where());
            destination.add(flight.getTo_where());
        }

        departureComboBox.setItems(FXCollections.observableArrayList(departure));
        destinationComboBox.setItems(FXCollections.observableArrayList(destination));
    }

    public void showError() {
        notificationLabel.setText("Вы не выбрали маршрут рейса");
        notificationPane.setVisible(true);
        notificationPane.setManaged(true);

        PauseTransition delay = new PauseTransition(Duration.seconds(1.5));
        delay.setOnFinished(event -> hideNotification());
        delay.play();
    }

    // Метод для скрытия уведомления
    public void hideNotification() {
        notificationPane.setVisible(false);
        notificationPane.setManaged(false);
    }
}
