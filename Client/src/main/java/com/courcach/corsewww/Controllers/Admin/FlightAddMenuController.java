package com.courcach.corsewww.Controllers.Admin;

import com.courcach.Server.Services.Admin.AdminRequest;
import com.courcach.Server.Services.ClassesForRequests.Airline;
import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FlightAddMenuController {


    @FXML
    private ComboBox<String> airlineComboBox;

    @FXML
    private TextField arrivalAirportField;

    @FXML
    private DatePicker arrivalDatePicker;

    @FXML
    private TextField arrivalTimeField;

    @FXML
    private TextField departureAirportField;

    @FXML
    private DatePicker departureDatePicker;

    @FXML
    private TextField departureTimeField;

    @FXML
    private TextField flightNumberField;

    @FXML
    private Button handleBack;

    @FXML
    private Button handleCancel;

    @FXML
    private Button handleClear;

    @FXML
    private Button handleSave;

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private TextField seatsNumberField;

    @FXML
    private Label notificationLabel;

    @FXML
    private VBox notificationPane;

    private List<Airline> companyNames;
    private List<String> names = new ArrayList<>();


    public void initialize() {
        statusComboBox.setItems(FXCollections.observableArrayList(Flight.flightStatus));
        ConnectionToServer connection = Model.getInstance().getConnectionToServer();
        connection.sendObject(new AdminRequest("companyRequest"));
        companyNames = (List<Airline>) connection.receiveObject();
        for(Airline airline : companyNames) {
            names.add(airline.getName());
        }
        airlineComboBox.getItems().setAll(names);
        handleBack.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleBack.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showFlightsControlMenu();
        });
        handleCancel.setOnAction(actionEvent -> {
           Stage stage = (Stage) handleCancel.getScene().getWindow();
           Model.getInstance().getViewFactory().closeStage(stage);
           Model.getInstance().getViewFactory().showFlightsControlMenu();
        });
        handleSave.setOnAction(actionEvent -> {
            try {
                String airlineName = airlineComboBox.getValue();
                Airline airline = null;
                for (Airline airlinee : companyNames) {
                    if (airlinee.getName().equals(airlineName)) {
                        airline = new Airline(airlinee.getAirline_id(), airlineName);
                        break;
                    }
                }

                String arrivalAirport = arrivalAirportField.getText();
                LocalTime arrivalTime = stringToLocalTime(arrivalTimeField.getText());
                String departureAirport = departureAirportField.getText();
                LocalTime departureTime = stringToLocalTime(departureTimeField.getText());
                String flightNumber = flightNumberField.getText();
                LocalDate departureDate = departureDatePicker.getValue();
                LocalDate arrivalDate = arrivalDatePicker.getValue();
                String flightStatus = statusComboBox.getSelectionModel().getSelectedItem();
                int seatsNumber = Integer.parseInt(seatsNumberField.getText());

                if (airlineName == null || airlineName.isEmpty() ||
                        arrivalAirport == null || arrivalAirport.isEmpty() ||
                        arrivalTime == null ||
                        departureAirport == null || departureAirport.isEmpty() ||
                        departureTime == null ||
                        flightNumber == null || flightNumber.isEmpty() ||
                        departureDate == null ||
                        arrivalDate == null ||
                        seatsNumber == 0) {
                    showError();
                    return;
                }

                if (departureDate.isAfter(arrivalDate) ||
                        (arrivalDate.isEqual(departureDate) && departureTime.isAfter(arrivalTime))) {
                    showError();
                    return;
                }

                Flight flight = new Flight(
                        flightNumber,
                        departureDate,
                        arrivalDate,
                        departureTime,
                        arrivalTime,
                        departureAirport,
                        arrivalAirport,
                        flightStatus,
                        airline
                );
                flight.setSeats_number(seatsNumber);

                connection.sendObject(new AdminRequest("addNewFlight", flight));

                Stage stage = (Stage) handleSave.getScene().getWindow();
                Model.getInstance().getViewFactory().closeStage(stage);
                Model.getInstance().getViewFactory().showFlightsControlMenu();

            } catch (Exception e) {
                e.printStackTrace();
                showError();
            }
        });

        handleClear.setOnAction(actionEvent -> {
            airlineComboBox.getSelectionModel().clearSelection();
            arrivalAirportField.clear();
            arrivalTimeField.clear();
            departureAirportField.clear();
            departureTimeField.clear();
            flightNumberField.clear();
            statusComboBox.getSelectionModel().clearSelection();
        });
    }
    public LocalTime stringToLocalTime(String timeString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return LocalTime.parse(timeString, formatter);
    }
    public void showError() {
        notificationLabel.setText("Вы не заполнили все поля");
        notificationPane.setVisible(true);
        notificationPane.setManaged(true);
        notificationPane.toFront();

        PauseTransition delay = new PauseTransition(Duration.seconds(1.5));
        delay.setOnFinished(event -> hideNotification());
        delay.play();
    }


    public void hideNotification() {
        notificationPane.setVisible(false);
        notificationPane.setManaged(false);
    }
}
