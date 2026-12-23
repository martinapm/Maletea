package com.maletea.front.controller.admin;

import com.maletea.front.util.DeleteButton;
import com.maletea.front.util.Navigator;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import com.maletea.model.Role;
import com.maletea.model.User;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class UsersController {

    @FXML private StackPane hero;
    @FXML private VBox usersBox;

    @FXML
    private void initialize() {
        Photos.round(hero);
        refresh();
    }

    private void refresh() {
        usersBox.getChildren().clear();
        for (User user : Session.users().getUsers()) {
            usersBox.getChildren().add(createRow(user));
        }
    }

    private HBox createRow(User user) {
        Label name = new Label(user.name());
        name.getStyleClass().add("template-name");
        if (!user.active()) {
            name.getStyleClass().add("inactive");
        }
        Label details = new Label(user.email() + ", " + user.role().getLabel().toLowerCase()
                + (user.active() ? "" : ". Desactivada"));
        details.getStyleClass().add("field-label");
        VBox texts = new VBox(name, details);
        texts.setMinWidth(0);
        HBox.setHgrow(texts, Priority.ALWAYS);

        HBox row = new HBox(20, texts);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("template-row");
        // Nadie puede borrarse, desactivarse ni quitarse el rol: así siempre queda al menos un administrador.
        if (user.email().equals(Session.getUser().email())) {
            Label you = new Label("Eres tú");
            you.getStyleClass().add("field-label");
            row.getChildren().add(you);
        } else {
            row.getChildren().addAll(createRoleButton(user), createActiveButton(user), new DeleteButton("la cuenta de " + user.name(), () -> {
                Session.users().deleteUser(user);
                refresh();
            }));
        }
        return row;
    }

    private Button createRoleButton(User user) {
        Button button = new Button(user.isAdmin() ? "QUITAR ADMINISTRADOR" : "HACER ADMINISTRADOR");
        button.getStyleClass().add("secondary");
        button.setAccessibleText(button.getText().toLowerCase() + " a " + user.name());
        button.setMinWidth(Button.USE_PREF_SIZE);
        button.setOnAction(event -> {
            Session.users().changeRole(user, user.isAdmin() ? Role.USER : Role.ADMIN);
            refresh();
        });
        return button;
    }

    private Button createActiveButton(User user) {
        Button button = new Button(user.active() ? "DESACTIVAR" : "ACTIVAR");
        button.getStyleClass().add("text-button");
        button.setAccessibleText(button.getText().toLowerCase() + " la cuenta de " + user.name());
        button.setMinWidth(90);
        button.setOnAction(event -> {
            Session.users().setActive(user, !user.active());
            refresh();
        });
        return button;
    }

    @FXML
    private void newUser() {
        Navigator.showNewUser();
    }
}
