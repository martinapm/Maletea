package com.maletea.front.controller.auth;

import com.maletea.front.util.Navigator;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import com.maletea.front.util.Validation;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;

public class LoginController {

    @FXML private StackPane photo;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        Photos.round(photo);
    }

    @FXML
    private void login() {
        String email = emailField.getText().trim();
        if (!Validation.isEmail(email)) {
            showError("Escribe un correo válido, por ejemplo ana@correo.es.");
            emailField.requestFocus();
            return;
        }
        if (passwordField.getText().isEmpty()) {
            showError("Escribe tu contraseña.");
            passwordField.requestFocus();
            return;
        }
        Session.users().login(email, passwordField.getText()).ifPresentOrElse(Session::start,
                () -> showError("El correo o la contraseña no son correctos."));
    }

    @FXML
    private void showRegister() {
        Navigator.showRegister();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
