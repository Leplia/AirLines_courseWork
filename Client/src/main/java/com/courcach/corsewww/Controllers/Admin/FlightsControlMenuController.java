package com.courcach.corsewww.Controllers.Admin;

import com.courcach.Server.Services.Admin.AdminRequest;
import com.courcach.Server.Services.ClassesForRequests.Airline;
import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import com.courcach.corsewww.Views.NotificationUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class FlightsControlMenuController {

    private List<Flight> flights;

    @FXML
    private TableColumn<Flight, String> airlineColumn;

    @FXML
    private TableColumn<Flight, LocalTime> arrivalColumn;

    @FXML
    private DatePicker dateFilter;

    @FXML
    private TableColumn<Flight, String> departureColumn;

    @FXML
    private TableColumn<Flight, String> flightNumberColumn;

    @FXML
    private TableView<Flight> flightsTable;

    @FXML
    private TableColumn<Flight, String> fromColumn;

    @FXML
    private Button handleAddFlight;

    @FXML
    private Button handleBackButton;

    @FXML
    private Button handleCancelFlight;

    @FXML
    private Button handleEditFlight;

    @FXML
    private Button handleRefresh;

    @FXML
    private Button handleSearch;

    @FXML
    private TextField searchField;

    @FXML
    private TableColumn<Flight, String> statusColumn;

    @FXML
    private ComboBox<String> statusFilter;

    @FXML
    private TableColumn<Flight, String> toColumn;

    public void initialize() {
        ConnectionToServer connection = Model.getInstance().getConnectionToServer();
        connection.sendObject(new AdminRequest("sendAllFlights"));
        flights = (List<Flight>) connection.receiveObject();
        initializeTable();
        handleBackButton.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleBackButton.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showMainAdminMenu();
        });
        handleCancelFlight.setOnAction(actionEvent -> {
           Stage stage = (Stage) handleCancelFlight.getScene().getWindow();
           Model.getInstance().getViewFactory().closeStage(stage);
           Model.getInstance().getViewFactory().showFlightAddMenu();
        });
        handleCancelFlight.setOnAction(actionEvent -> {
            Flight selectedFlight = flightsTable.getSelectionModel().getSelectedItem();
            if (selectedFlight != null) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Подтверждение отмены");
                alert.setHeaderText("Вы уверены, что хотите отменить этот рейс?");
                alert.setContentText("Рейс: " + selectedFlight.getFlight_id() + " (" +
                        selectedFlight.getFrom_where() + " → " + selectedFlight.getTo_where() + ")");
                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    selectedFlight.setFlight_status("Отменён");
                    connection.sendObject(new AdminRequest("cancelFlight", selectedFlight));
                    flightsTable.refresh();
                }
            } else {
                // Уведомление об ошибке
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Ошибка");
                errorAlert.setHeaderText("Не выбран рейс для отмены");
                errorAlert.setContentText("Пожалуйста, выберите рейс из списка.");
                errorAlert.showAndWait();
            }
        });

        handleEditFlight.setOnAction(actionEvent -> {
            Flight selectedPlace = flightsTable.getSelectionModel().getSelectedItem();
            if(selectedPlace == null) {
                //NotificationUtil.showErrorNotification(notificationPane,"Выберите товар для редактирования");
                return;
            }
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Admin/EditFlightDialog.fxml"));
                DialogPane dialogPane = loader.load();
                EditFlightDialogController controller = loader.getController();
                Dialog<Void> dialog = new Dialog<>();
                dialog.setTitle("Окно редактирования");
                dialog.setDialogPane(dialogPane);
                controller.setDialog(dialog);
                controller.setFlight(selectedPlace);
                dialog.showAndWait();
            } catch (IOException e) {
                //NotificationUtil.showErrorNotification(notificationPane,"Ошибка загрузки диалога");
                e.printStackTrace();
                return ;
            }
            Stage stage = (Stage) handleEditFlight.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showFlightsControlMenu();
        });
        handleRefresh.setOnAction(actionEvent -> {
           Stage stage = (Stage) handleRefresh.getScene().getWindow();
           Model.getInstance().getViewFactory().closeStage(stage);
           Model.getInstance().getViewFactory().showFlightsControlMenu();
        });
        handleSearch.setOnAction(actionEvent -> {

        });
        handleAddFlight.setOnAction(actionEvent -> {
           Stage stage = (Stage) handleAddFlight.getScene().getWindow();
           Model.getInstance().getViewFactory().closeStage(stage);
           Model.getInstance().getViewFactory().showFlightAddMenu();
        });
    }

    private void initializeTable() {
        flightNumberColumn.setCellValueFactory(new PropertyValueFactory<>("flight_number"));
        airlineColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getAirline().getName()));
        fromColumn.setCellValueFactory(new PropertyValueFactory<>("from_where"));
        toColumn.setCellValueFactory(new PropertyValueFactory<>("to_where"));
        departureColumn.setCellValueFactory(new PropertyValueFactory<>("departure_time"));
        arrivalColumn.setCellValueFactory(new PropertyValueFactory<>("arrival_time"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("flight_status"));

        updateFlightsTable();
    }

    private void updateFlightsTable() {
        flightsTable.setItems(FXCollections.observableArrayList(flights));
    }
}
