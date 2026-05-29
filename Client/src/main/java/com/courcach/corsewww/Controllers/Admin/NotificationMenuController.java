package com.courcach.corsewww.Controllers.Admin;

import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import com.courcach.Server.Services.Admin.AdminRequest;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.Optional;

public class NotificationMenuController {

    @FXML private TextArea notificationTextArea;
    @FXML private Button saveButton;
    @FXML private Button clearButton;
    @FXML private Button handleBackButton;
    ConnectionToServer connection = Model.getInstance().getConnectionToServer();
    String notification="";

    @FXML
    public void initialize() {
        connection.sendObject(new AdminRequest("sendNotification"));
        notification = (String) connection.receiveObject();
        notificationTextArea.setText(notification);
        handleBackButton.setOnAction(actionEvent -> {
            if (isTextChanged()) askSaveBeforeExit();
            else {
                closeWindow();
            }

        });
        saveButton.setOnAction(actionEvent -> {
            saveNotificationToServer();
        });
        clearButton.setOnAction(actionEvent ->{
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Подтверждение");
            alert.setHeaderText("Очистка уведомления");
            alert.setContentText("Вы уверены, что хотите очистить текст уведомления?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                notificationTextArea.clear();
            }
        });
    }

    private boolean isTextChanged() {
        return !notificationTextArea.getText().equals(notification);
    }


    private void saveNotificationToServer() {
        try {
            String notificationText = notificationTextArea.getText();
            connection.sendObject(new AdminRequest("saveNotification", notificationText));
            notification=notificationTextArea.getText();
        } catch (Exception e) {
            System.err.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private void askSaveBeforeExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Сохранение изменений");
        alert.setHeaderText("У вас есть несохраненные изменения");
        alert.setContentText("Хотите сохранить изменения перед выходом?");

        ButtonType saveButton = new ButtonType("Сохранить");
        ButtonType discardButton = new ButtonType("Не сохранять");
        ButtonType cancelButton = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(saveButton, discardButton, cancelButton);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == saveButton) {
                saveNotificationToServer();
                closeWindow();
            } else if (result.get() == discardButton) {
                closeWindow();
            }
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) notificationTextArea.getScene().getWindow();
        Model.getInstance().getViewFactory().closeStage(stage);
        Model.getInstance().getViewFactory().showMainAdminMenu();
    }
}