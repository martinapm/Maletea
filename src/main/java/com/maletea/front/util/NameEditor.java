package com.maletea.front.util;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.function.Consumer;

/** Fila para cambiar un nombre sin salir de la lista. Intro guarda y Escape cancela. */
public class NameEditor extends HBox {

    private final TextField field;
    private final Consumer<String> onSave;

    public NameEditor(String name, Consumer<String> onSave, Runnable onCancel) {
        super(4);
        this.onSave = onSave;
        getStyleClass().addAll("item-row", "name-editor");

        field = new TextField(name);
        field.setAccessibleText("Nombre nuevo de " + name);
        field.setOnAction(event -> save());
        field.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                onCancel.run();
            }
        });
        HBox.setHgrow(field, Priority.ALWAYS);

        Button save = new Button("Guardar");
        save.setOnAction(event -> save());
        Button cancel = new Button("Cancelar");
        cancel.setOnAction(event -> onCancel.run());
        for (Button button : new Button[]{save, cancel}) {
            button.getStyleClass().setAll("row-button", "small");
            button.setMinWidth(Region.USE_PREF_SIZE);
        }
        getChildren().addAll(field, save, cancel);

        // El cursor solo se puede poner en el campo cuando la fila ya está en la pantalla.
        Platform.runLater(() -> {
            field.requestFocus();
            field.selectAll();
        });
    }

    private void save() {
        String name = field.getText().trim();
        if (name.isEmpty()) {
            field.requestFocus();
        } else {
            onSave.accept(name);
        }
    }
}
