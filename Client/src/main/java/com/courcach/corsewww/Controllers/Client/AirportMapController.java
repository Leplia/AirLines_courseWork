package com.courcach.corsewww.Controllers.Client;

import com.courcach.corsewww.Models.Model;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;

import java.awt.event.MouseEvent;

public class AirportMapController {
    @FXML
    private Button handleBack;

    @FXML
    private VBox infoPanel;

    @FXML
    private Label locationDescription;

    @FXML
    private Label locationInfo;

    @FXML
    private AnchorPane mapPane;

    @FXML
    private Circle security;

    @FXML
    private Circle terminal1;

    @FXML
    private Circle terminal2;

    public void initialize() {
        handleBack.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleBack.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showMainUserMenu();
        });
    }

    @FXML
    private void handleTerminalClick(javafx.scene.input.MouseEvent event) {
        Shape source = (Shape) event.getSource();

        if (source == terminal1) {
            showLocationInfo("Терминал 1",
                    "Основной пассажирский терминал: " +
                            "Регистрация на рейсы первого порядка, " +
                            "Кафе и рестораны, " +
                            "Магазины Duty Free, " +
                            "Зона ожидания.");
        }
        else if (source == terminal2) {
            showLocationInfo("Терминал 2",
                    "Бизнес-терминал: " +
                            "Регистрация на рейсы второго порядка," +
                            "VIP-залы, " +
                            "Конференц-залы," +
                            "Бизнес-центр.");
        }
    }

    @FXML
    private void handleSecurityClick() {
        showLocationInfo("Контроль безопасности",
                "Зона досмотра:" +
                        "Паспортный контроль, " +
                        "Таможенный досмотр, " +
                        "Служба безопасности. " +
                        "Время работы: круглосуточно");
    }

    private void showLocationInfo(String title, String description) {
        locationInfo.setText(title);
        locationDescription.setText(description);
    }
}