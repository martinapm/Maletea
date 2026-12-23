package com.maletea.front.controller.admin;

import com.maletea.front.controller.FormController;
import com.maletea.front.util.Navigator;
import com.maletea.front.util.Session;
import com.maletea.front.util.Validation;
import com.maletea.model.Role;
import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/** El administrador crea una cuenta para otra persona. */
public class UserFormController extends FormController {

    @FXML private StackPane hero;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    /** Se ve lo que se escribe, porque hay que decírsela a la otra persona. */
    @FXML private TextField passwordField;
    @FXML private HBox roleBox;

    private final ToggleGroup roleGroup = new ToggleGroup();

    @Override
    protected Region getPhoto() {
        return hero;
    }

    @Override
    protected void initialize() {
        super.initialize();
        for (Role role : Role.values()) {
            RadioButton button = new RadioButton(role.getLabel());
            button.getStyleClass().add("option");
            button.setToggleGroup(roleGroup);
            button.setUserData(role);
            roleBox.getChildren().add(button);
        }
        roleGroup.selectToggle(roleGroup.getToggles().getFirst());
    }

    @FXML
    private void save() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        if (name.isEmpty()) {
            showError("Escribe un nombre.", nameField);
        } else if (!Validation.isEmail(email)) {
            showError("Escribe un correo válido, por ejemplo ana@correo.es.", emailField);
        } else if (password.length() < Validation.MIN_PASSWORD_LENGTH) {
            showError("La contraseña debe tener al menos " + Validation.MIN_PASSWORD_LENGTH + " caracteres.",
                    passwordField);
        } else {
            Role role = (Role) roleGroup.getSelectedToggle().getUserData();
            Session.users().createUser(name, email, password, role).ifPresentOrElse(
                    user -> Navigator.showUsers(),
                    () -> showError("Ya hay una cuenta con ese correo.", emailField));
        }
    }

    private void showError(String message, TextField field) {
        showError(message);
        field.requestFocus();
    }

    @FXML
    private void cancel() {
        Navigator.showUsers();
    }
}
