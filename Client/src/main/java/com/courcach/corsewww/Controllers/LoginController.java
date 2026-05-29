package com.courcach.corsewww.Controllers;

import com.courcach.Server.Services.AuthRequest;
import com.courcach.Server.Services.AuthResponse;
import com.courcach.Server.Services.ClassesForRequests.Users;
import com.courcach.Server.Services.Client.ClientRequest;
import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import com.courcach.corsewww.Views.NotificationUtil;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginController {
    @FXML
    private Button signUpBut;

    @FXML
    private Button enterBut;


    @FXML
    private TextField loginInput;

    @FXML
    private TextField passwordInput;

    @FXML
    private StackPane notificationPane;


    public void initialize() {
        signUpBut.setOnAction(e -> {
            Stage stage = (Stage) signUpBut.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showRegistrationWindow();
        });

        enterBut.setOnAction(e -> {
            String login = loginInput.getText();
            String password = passwordInput.getText();
            if(login.isEmpty() || password.isEmpty()) {
                NotificationUtil.showErrorNotification(notificationPane,"Введены не все поля");
                return;
            }
            ConnectionToServer connection = Model.getInstance().getConnectionToServer();
            connection.sendObject(new AuthRequest(login,password,"LOGIN"));
            AuthResponse response = (AuthResponse) connection.receiveObject();
            if(response.getMessage().contains("Неверно")) {
                NotificationUtil.showErrorNotification(notificationPane,"Неправильный логин или пароль");
                return;
            }
            if (response.getMessage().contains("заблокирован")) {
                NotificationUtil.showErrorNotification(notificationPane,"Ваш аккаунт был заблокирован");
                return;
            }
            Model.getInstance().setCurrentUser(new Users(response.getUser().getLogin(),response.getUser().getFirstName(),response.getUser().getLastName(),response.getUser().getRole(),response.getUser().getEmail(),response.getUser().getIsBlocked()));
            Stage stage = (Stage) enterBut.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            switch (response.getRole()){
                case "admin":
                    Model.getInstance().getViewFactory().showMainAdminMenu();
                    break;
                case "user":
                    showNotification();
                    Model.getInstance().getViewFactory().showClientWindow();
                    break;
            }
        });
    }

    private void showNotification(){
        ConnectionToServer connection=Model.getInstance().getConnectionToServer();
        connection.sendObject(new ClientRequest("sendUserNotification"));
        String notification = (String) connection.receiveObject();
        if(!notification.isEmpty()){
            Alert alert = new Alert(Alert.AlertType.NONE);
            alert.setTitle("Уведомление системы");

            Label header = new Label("Новое уведомление:");
            header.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

            TextArea content = new TextArea(notification);
            content.setEditable(false);
            content.setWrapText(true);
            content.setStyle("-fx-font-size: 14px;");

            VBox vbox = new VBox(10, header, content);
            vbox.setPadding(new Insets(15));

            alert.getDialogPane().setContent(vbox);
            alert.getDialogPane().getButtonTypes().add(ButtonType.OK);

            alert.getDialogPane().setPrefSize(600, 400);

            alert.showAndWait();
        }
    }
}