package com.maletea.front.controller.user;

import com.maletea.front.util.Navigator;
import com.maletea.front.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Menú que va encima de la foto en todas las pantallas del usuario. */
public class MenuController {

    @FXML private Label userLabel;
    @FXML private Button adminButton;

    @FXML
    private void initialize() {
        boolean admin = Session.getUser().isAdmin();
        userLabel.setText(Session.getUser().name().toUpperCase());
        // El administrador ve "ADMINISTRAR" en lugar de su nombre, porque no caben los dos.
        userLabel.setVisible(!admin);
        userLabel.setManaged(!admin);
        adminButton.setVisible(admin);
        adminButton.setManaged(admin);
    }

    @FXML
    private void showTrips() {
        Navigator.showTrips();
    }

    @FXML
    private void showTemplates() {
        Navigator.showTemplates();
    }

    @FXML
    private void showHistory() {
        Navigator.showHistory();
    }

    @FXML
    private void newTrip() {
        Navigator.showNewTrip();
    }

    @FXML
    private void showAdmin() {
        Navigator.showRules();
    }

    @FXML
    private void logout() {
        Session.close();
    }
}
