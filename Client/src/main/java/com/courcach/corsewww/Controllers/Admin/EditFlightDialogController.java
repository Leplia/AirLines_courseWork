package com.courcach.corsewww.Controllers.Admin;

import com.courcach.Server.Services.Admin.AdminRequest;
import com.courcach.Server.Services.ClassesForRequests.Airline;
import com.courcach.Server.Services.ClassesForRequests.Flight;
import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class EditFlightDialogController {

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
    private ButtonType saveButtonType;


    @FXML
    private TextField seatsNumberField;

    @FXML
    private ButtonType closeButtonType;

    @FXML
    private ComboBox<String> statusComboBox;

    private Dialog<Void> dialog;
    private Flight flight;

    private final ConnectionToServer connection = Model.getInstance().getConnectionToServer();
    private final List<String> airlineNames = new ArrayList<>();
    private List<Airline> airlines = new ArrayList<>();


    public void setDialog(Dialog<Void> dialog) {
        this.dialog = dialog;

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setOnAction(actionEvent -> {
                connection.sendObject(new AdminRequest("changeFlight", getUpdatedFlight()));
                dialog.setResult(null);
                dialog.close();
        });

        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(closeButtonType);
        cancelButton.setOnAction(actionEvent -> {
            dialog.setResult(null);
            dialog.close();
        });
    }

    public void setFlight(Flight flight) {
        this.flight = flight;

        connection.sendObject(new AdminRequest("companyRequest"));
        airlines = (List<Airline>) connection.receiveObject();

        airlineNames.clear();
        for (Airline airline : airlines) {
            airlineNames.add(airline.getName());
        }

        airlineComboBox.getItems().setAll(airlineNames);
        airlineComboBox.setValue(flight.getAirline().getName());

        flightNumberField.setText(flight.getFlight_number());
        departureAirportField.setText(flight.getFrom_where());
        arrivalAirportField.setText(flight.getTo_where());
        seatsNumberField.setText(String.valueOf(flight.getSeats_number()));
        departureDatePicker.setValue(flight.getDeparture_date());
        departureTimeField.setText(flight.getDeparture_time().toString());
        arrivalDatePicker.setValue(flight.getArrival_date());
        arrivalTimeField.setText(flight.getArrival_time().toString());

        statusComboBox.getItems().setAll(Flight.flightStatus);
        statusComboBox.setValue(flight.getFlight_status());
    }

    public Flight getUpdatedFlight() {
        if (flight == null) return null;

        Airline chosenAirline = airlines.stream()
                .filter(a -> Objects.equals(a.getName(), airlineComboBox.getValue()))
                .findFirst()
                .orElse(null);

        flight.setAirline(chosenAirline);
        flight.setFrom_where(departureAirportField.getText());
        flight.setTo_where(arrivalAirportField.getText());
        flight.setSeats_number(Integer.parseInt(seatsNumberField.getText()));
        flight.setDeparture_date(departureDatePicker.getValue());
        flight.setDeparture_time(LocalTime.parse(departureTimeField.getText()));
        flight.setArrival_date(arrivalDatePicker.getValue());
        flight.setArrival_time(LocalTime.parse(arrivalTimeField.getText()));
        flight.setFlight_status(statusComboBox.getValue());

        return flight;
    }
}
