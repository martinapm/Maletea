package com.maletea.front.controller.auth;

import com.maletea.front.controller.FormController;
import com.maletea.front.util.Navigator;
import com.maletea.front.util.Session;
import com.maletea.front.util.Validation;
import com.maletea.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

public class LoginController extends FormController {

    @FXML private StackPane photo;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    @Override
    protected Region getPhoto() {
        return photo;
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
        Session.users().login(email, passwordField.getText()).ifPresentOrElse(this::enter,
                () -> showError("El correo o la contraseña no son correctos."));
    }

    private void enter(User user) {
        if (user.active()) {
            Session.start(user);
        } else {
            showError("Esta cuenta está desactivada. Habla con quien administra Maletea.");
        }
    }

    @FXML
    private void showRegister() {
        Navigator.showRegister();
    }
}
