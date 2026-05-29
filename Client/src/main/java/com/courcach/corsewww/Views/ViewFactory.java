package com.courcach.corsewww.Views;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;


public class ViewFactory {

    // SignIn SignUp Windows
    public  void showLoginWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/login.fxml"));
        createStage(fxmlLoader);
    }

    public  void showRegistrationWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/registration.fxml"));
        createStage(fxmlLoader);
    }
    
    // Admin Section
    public  void showMainAdminMenu() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Admin/MainAdminMenu.fxml"));
        createStage(fxmlLoader);
    }

    public  void showFlightsControlMenu() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Admin/FlightControlMenu.fxml"));
        createStage(fxmlLoader);
    }

    public  void showUserControlMenu() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Admin/UserControlMenu.fxml"));
        createStage(fxmlLoader);
    }

    public  void showNotificationMenu() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Admin/NotificationMenu.fxml"));
        createStage(fxmlLoader);
    }

    public  void showFlightAddMenu() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Admin/FlightAddMenu.fxml"));
        createStage(fxmlLoader);
    }


    // Client section
    public void showMainUserMenu(){
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Client/MainUserMenu.fxml"));
        createStage(fxmlLoader);
    }

    public  void showClientWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Client/MainUserMenu.fxml"));
        createStage(fxmlLoader);
    }

    public  void showTicketsMenu() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Client/TicketsMenu.fxml"));
        createStage(fxmlLoader);
    }
    public  void showFlightSearch() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Client/FlightSearch.fxml"));
        createStage(fxmlLoader);
    }
    public  void showBaggageTracking() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Client/BaggageTracking.fxml"));
        createStage(fxmlLoader);
    }
    public void showRestaurantMenu() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Client/RestaurantMenu.fxml"));
        createStage(fxmlLoader);
    }
    public  void showAirportMapViewer() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/Fxml/Client/AirportMapViewer.fxml"));
        createStage(fxmlLoader);
    }
    public  void showProfileViewer() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Fxml/Client/Profile.fxml"));
        createStage(fxmlLoader);
    }


    private void createStage(FXMLLoader fxmlLoader) {
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load());
        } catch (Exception e) {
            e.printStackTrace();
        }
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.resizableProperty().setValue(Boolean.FALSE);
        stage.setTitle("BabelUp");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/Images/logo.png")));
        stage.show();
    }

    public void closeStage(Stage stage) {
        stage.close();
    }
}
