package com.maletea;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/auth/login.fxml"));
        Scene scene = new Scene(loader.load(), 900, 600);
        stage.setTitle("Maletea");
        stage.setScene(scene);
        stage.show();
    }
}
