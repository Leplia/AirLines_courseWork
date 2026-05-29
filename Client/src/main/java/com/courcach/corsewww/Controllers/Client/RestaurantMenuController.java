package com.courcach.corsewww.Controllers.Client;

import com.courcach.corsewww.Models.Model;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.awt.event.MouseEvent;
import java.io.InputStream;

public class RestaurantMenuController {

    @FXML
    private RadioButton atAirportRadio;

    @FXML
    private Button handleBack;

    @FXML
    private Label notificationLabel;

    @FXML
    private VBox notificationPane;

    @FXML
    private RadioButton onBoardRadio;

    @FXML
    private ImageView photo;

    public void initialize() {
        onBoardRadio.setOnAction(e -> {
            atAirportRadio.setSelected(false);
            loadMenuImages("/Images/airportMenu_out.png");
            showNotification("Загружено меню на борту.");
        });
        atAirportRadio.setOnAction(e -> {
            onBoardRadio.setSelected(false);
            loadMenuImages("/Images/airportMenu_in.png");
            showNotification("Загружено меню в аэропорту.");
        });
        handleBack.setOnAction(actionEvent -> {
            Stage stage = (Stage) handleBack.getScene().getWindow();
            Model.getInstance().getViewFactory().closeStage(stage);
            Model.getInstance().getViewFactory().showMainUserMenu();
        });
    }


    private void loadMenuImages(String imagePath) {
        try {
            Image image = new Image(getClass().getResource(imagePath).toExternalForm());
            photo.setImage(image);
        } catch (Exception e) {
            showNotification("Ошибка загрузки изображения: " + imagePath);
            e.printStackTrace();
        }
    }

    private void showNotification(String message) {
        notificationLabel.setText(message);
        notificationPane.setVisible(true);
        notificationPane.setManaged(true);

        new Thread(() -> {
            try {
                Thread.sleep(1500);
                javafx.application.Platform.runLater(() -> {
                    notificationPane.setVisible(false);
                    notificationPane.setManaged(false);
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void handleBackClick(MouseEvent event) {
        showNotification("Кнопка 'Назад' нажата.");
    }
}
