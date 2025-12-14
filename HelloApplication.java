package com.example.demo4;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        //Start login page - Admin or Customer
        LoginController login = new LoginController(stage);
        Scene scene = new Scene(login.getView(), 400, 300);
        stage.setScene(scene);
        stage.setTitle("Login");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
