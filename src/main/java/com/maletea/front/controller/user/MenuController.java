package com.maletea.front.controller.user;

import com.maletea.front.util.Navigator;
import com.maletea.front.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Menú que va encima de la foto en todas las pantallas del usuario. */
public class MenuController {

    @FXML private Label userLabel;

    @FXML
    private void initialize() {
        userLabel.setText(Session.getUserName().toUpperCase());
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
    private void logout() {
        Session.setUserName(null);
        Navigator.showLogin();
    }
}
