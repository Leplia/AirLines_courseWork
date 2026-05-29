package com.courcach.corsewww.Controllers.Client;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class BaggageTrackingController {

    @FXML
    private TextField baggageIdField;

    @FXML
    private TableView<?> baggageTable;

    @FXML
    private TableColumn<?, ?> baggageIdColumn;

    @FXML
    private TableColumn<?, ?> passengerNameColumn;

    @FXML
    private TableColumn<?, ?> flightNumberColumn;

    @FXML
    private TableColumn<?, ?> locationColumn;

    @FXML
    private TableColumn<?, ?> statusColumn;

    @FXML
    private void handleSearchBaggage() {
        String id = baggageIdField.getText();
        System.out.println("Поиск багажа по ID: " + id);
        // TODO: Реализовать поиск багажа по введённому ID
    }

    @FXML
    private void handleRefreshBaggage() {
        System.out.println("Обновление списка багажа...");
        // TODO: Реализовать обновление таблицы багажа
    }
}
