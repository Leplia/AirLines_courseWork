package com.courcach.corsewww.Controllers.Admin;

import com.courcach.Server.Services.Admin.AdminRequest;
import com.courcach.corsewww.Models.ConnectionToServer;
import com.courcach.corsewww.Models.Model;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.awt.event.ActionEvent;
import java.beans.EventHandler;

public class MainAdminMenuController {

    @FXML
    private Button handleFlightsManagement;

    @FXML
    private Button handleLogout;

    @FXML
    private Button handleNotifications;

    @FXML
    private Button handleUsersManagement;

    public void initialize() {
        ConnectionToServer connection = Model.getInstance().getConnectionToServer();
        handleLogout.setOnAction(actionEvent -> {
           connection.sendObject(new AdminRequest("exit"));
           Stage stage = (Stage) handleLogout.getScene().getWindow();
           Model.getInstance().getViewFactory().closeStage(stage);
           Model.getInstance().getViewFactory().showLoginWindow();
        });
        handleFlightsManagement.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleFlightsManagement.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showFlightsControlMenu();
        });
        handleNotifications.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleNotifications.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showNotificationMenu();
        });
        handleUsersManagement.setOnAction(actionEvent -> {
           Stage stage = (Stage) handleUsersManagement.getScene().getWindow();
           Model.getInstance().getViewFactory().closeStage(stage);
           Model.getInstance().getViewFactory().showUserControlMenu();
        });
    }

}
