package com.maletea.front.controller.admin;

import com.maletea.front.util.Navigator;
import com.maletea.front.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Menú que va encima de la foto en las pantallas del administrador. */
public class AdminMenuController {

    @FXML private Label userLabel;

    @FXML
    private void initialize() {
        userLabel.setText(Session.getUser().name().toUpperCase());
    }

    @FXML
    private void showRules() {
        Navigator.showRules();
    }

    @FXML
    private void showCategories() {
        Navigator.showCategories();
    }

    @FXML
    private void showUsers() {
        Navigator.showUsers();
    }

    @FXML
    private void showTrips() {
        Navigator.showTrips();
    }

    @FXML
    private void logout() {
        Session.close();
    }
}
