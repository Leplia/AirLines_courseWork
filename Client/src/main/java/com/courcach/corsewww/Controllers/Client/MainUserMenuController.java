package com.courcach.corsewww.Controllers.Client;

import com.courcach.Server.Services.Client.ClientRequest;
import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Insets;

import java.awt.*;

public class MainUserMenuController {

    @FXML
    private Button handleBaggageTracking;

    @FXML
    private Button handleFlights;

    @FXML
    private Button handleAirportMapView;

    @FXML
    private Button handleProfile;

    @FXML
    private Button handleRestaurantMenu;

    @FXML
    private Button handleTickets;

    public void initialize() {
        handleTickets.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleTickets.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showTicketsMenu();
        });
        handleFlights.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleFlights.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showFlightSearch();
        });
        handleBaggageTracking.setOnAction(event -> {
           Stage stage = (Stage) handleBaggageTracking.getScene().getWindow();
           Model.getInstance().getViewFactory().closeStage(stage);
           Model.getInstance().getViewFactory().showBaggageTracking();
        });
        handleRestaurantMenu.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleRestaurantMenu.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showRestaurantMenu();
        });
        handleAirportMapView.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleAirportMapView.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showAirportMapViewer();
        });
        handleProfile.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleProfile.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showProfileViewer();
        });
    }
}
