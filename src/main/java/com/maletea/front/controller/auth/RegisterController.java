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

public class RegisterController {

    @FXML private StackPane photo;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField repeatField;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        Photos.round(photo);
    }

    @FXML
    private void register() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Escribe tu nombre.", nameField);
            return;
        }
        if (!Validation.isEmail(emailField.getText().trim())) {
            showError("Escribe un correo válido, por ejemplo ana@correo.es.", emailField);
            return;
        }
        if (passwordField.getText().length() < Validation.MIN_PASSWORD_LENGTH) {
            showError("La contraseña debe tener al menos " + Validation.MIN_PASSWORD_LENGTH + " caracteres.",
                    passwordField);
            return;
        }
        if (!passwordField.getText().equals(repeatField.getText())) {
            showError("Las contraseñas no coinciden.", repeatField);
            return;
        }
        // PENDIENTE: guardar la cuenta con el servicio de autenticación y avisar si el correo ya existe.
        // De momento entra sin guardar nada.
        Session.setUserName(name);
        Navigator.showTrips();
    }

    private void showError(String message, TextField field) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
        field.requestFocus();
    }

    @FXML
    private void showLogin() {
        Navigator.showLogin();
    }
}
