package com.maletea.front.controller.admin;

import com.maletea.front.util.DeleteButton;
import com.maletea.front.util.NameEditor;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class CategoriesController {

    @FXML private StackPane hero;
    @FXML private VBox categoriesBox;
    @FXML private TextField newCategoryField;
    @FXML private Label errorLabel;

    @FXML
    private void initialize() {
        Photos.round(hero);
        refresh();
    }

    private void refresh() {
        showError("");
        categoriesBox.getChildren().clear();
        for (String category : Session.rules().getCategories()) {
            categoriesBox.getChildren().add(createRow(category));
        }
    }

    private HBox createRow(String category) {
        long size = Session.rules().getRules().stream().filter(rule -> rule.category().equals(category)).count();
        Label name = new Label(category);
        Label details = new Label(size + (size == 1 ? " elemento" : " elementos"));
        details.getStyleClass().add("field-label");
        VBox texts = new VBox(2, name, details);
        texts.setMinWidth(0);
        HBox.setHgrow(texts, Priority.ALWAYS);

        HBox row = new HBox(20);
        Button edit = new Button("EDITAR");
        edit.getStyleClass().add("text-button");
        edit.setAccessibleText("Cambiar el nombre de " + category);
        edit.setMinWidth(Button.USE_PREF_SIZE);
        edit.setOnAction(event -> editName(category, row));
        Button delete = new DeleteButton("la categoría " + category, () -> delete(category, size));

        row.getChildren().addAll(texts, edit, delete);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("item-row");
        return row;
    }

    private void editName(String category, HBox row) {
        NameEditor editor = new NameEditor(category, name -> {
            // Se permite cambiar solo las mayúsculas de su propio nombre.
            if (!name.equalsIgnoreCase(category) && exists(name)) {
                showError("Ya hay una categoría con ese nombre.");
                return;
            }
            Session.rules().renameCategory(category, name);
            refresh();
        }, this::refresh);
        categoriesBox.getChildren().set(categoriesBox.getChildren().indexOf(row), editor);
    }

    private void delete(String category, long size) {
        if (size > 0) {
            refresh();
            showError("«" + category + "» todavía tiene elementos. Bórralos o pásalos a otra categoría.");
            return;
        }
        if (Session.rules().getCategories().size() == 1) {
            refresh();
            showError("Tiene que quedar al menos una categoría.");
            return;
        }
        Session.rules().deleteCategory(category);
        refresh();
    }

    @FXML
    private void addCategory() {
        String name = newCategoryField.getText().trim();
        if (name.isEmpty()) {
            newCategoryField.requestFocus();
            return;
        }
        if (exists(name)) {
            showError("Ya hay una categoría con ese nombre.");
            return;
        }
        Session.rules().addCategory(name);
        newCategoryField.clear();
        refresh();
    }

    private static boolean exists(String name) {
        return Session.rules().getCategories().stream().anyMatch(name::equalsIgnoreCase);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(!message.isEmpty());
        errorLabel.setManaged(!message.isEmpty());
    }
}
