package com.maletea.front.controller.auth;

import com.maletea.front.controller.FormController;
import com.maletea.front.util.Navigator;
import com.maletea.front.util.Session;
import com.maletea.front.util.Validation;
import com.maletea.model.Role;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class RegisterController extends FormController {

    @FXML private StackPane photo;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField repeatField;

    @Override
    protected Region getPhoto() {
        return photo;
    }

    @FXML
    private void register() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showError("Escribe tu nombre.", nameField);
            return;
        }
        String email = emailField.getText().trim();
        if (!Validation.isEmail(email)) {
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
        Session.users().createUser(name, email, passwordField.getText(), Role.USER).ifPresentOrElse(Session::start,
                () -> showError("Ya hay una cuenta con ese correo.", emailField));
    }

    private void showError(String message, TextField field) {
        showError(message);
        field.requestFocus();
    }

    @FXML
    private void showLogin() {
        Navigator.showLogin();
    }
}
