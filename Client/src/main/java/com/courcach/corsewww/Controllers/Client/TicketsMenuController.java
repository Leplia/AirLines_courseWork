package com.courcach.corsewww.Controllers.Client;

import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.Server.Services.ClassesForRequests.Ticket;
import com.courcach.Server.Services.Client.ClientRequest;
import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class TicketsMenuController {

    private ObservableList<Ticket> tickets = FXCollections.observableArrayList();

    @FXML
    private TableColumn<Ticket, String> flightColumn;

    @FXML
    private TableColumn<Ticket, String> flightIDColumn;

    @FXML
    private Button handleAddTicket;

    @FXML
    private Button handleBack;

    @FXML
    private Button handleDeleteTicket;

    @FXML
    private Button handleRefreshTickets;

    @FXML
    private TableColumn<Ticket, String> passengerNameColumn;

    @FXML
    private TableColumn<Ticket, Integer> seatColumn;

    @FXML
    private TableColumn<Ticket, String> ticketIdColumn;

    @FXML
    private TableView<Ticket> ticketsTable;

    @FXML
    private TableColumn<Ticket, String> timeColumn;

    public void initialize() {
        ConnectionToServer connection = Model.getInstance().getConnectionToServer();
        connection.sendObject(new ClientRequest("getUserTickets", Model.getInstance().getCurrentUser()));
        List<Ticket> ticketsNew = (List<Ticket>) connection.receiveObject();
        tickets.setAll(ticketsNew);
        initializeTable(tickets);
        handleBack.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleBack.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showMainUserMenu();
        });
        handleAddTicket.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleAddTicket.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showFlightSearch();
        });
        handleRefreshTickets.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleRefreshTickets.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showTicketsMenu();
        });
        handleDeleteTicket.setOnAction(actionEvent -> {
            Ticket selectedTicket = ticketsTable.getSelectionModel().getSelectedItem();

            if (selectedTicket == null) {
                showAlert(Alert.AlertType.WARNING, "Не выбран билет",
                        "Пожалуйста, выберите билет для возврата");
                return;
            }

            // Диалог подтверждения
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Подтверждение возврата");
            confirmation.setHeaderText("Возврат билета #" + selectedTicket.getTicketId());
            confirmation.setContentText("Вы уверены, что хотите вернуть этот билет?");

            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK && selectedTicket.getFlight()!=null) {
                connection.sendObject(new ClientRequest("cancelTicket", ticketsTable.getSelectionModel().getSelectedItem()));
                ticketsTable.getItems().remove(selectedTicket);
            }
        });
    }

    private void initializeTable(List<Ticket> tickets) {
        ticketIdColumn.setCellValueFactory(new PropertyValueFactory<>("ticketId"));

        passengerNameColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getUserLastName() + " " +
                                cellData.getValue().getUserFirstName()
                )
        );

        flightIDColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFlight().getFlight_id())
        );

        flightColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getFlight().getFrom_where() + " → " +
                                cellData.getValue().getFlight().getTo_where()
                )
        );

        timeColumn.setCellValueFactory(cellData -> {
            Flight flight = cellData.getValue().getFlight();
            String timeString = flight.getDeparture_date().toString() + " " +
                    flight.getDeparture_time().format(DateTimeFormatter.ofPattern("HH:mm"));
            return new SimpleObjectProperty<>(timeString);
        });


        seatColumn.setCellValueFactory(new PropertyValueFactory<>("seat"));

        ticketsTable.setItems(FXCollections.observableArrayList(tickets));
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}