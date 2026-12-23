package com.maletea.front.util;

import javafx.scene.control.Button;

/** Botón de borrar: el primer clic pide confirmación y el segundo borra. Si se va a otro sitio, vuelve a empezar. */
public class DeleteButton extends Button {

    /** @param what lo que se borra, para los lectores de pantalla: "la plantilla Playa" */
    public DeleteButton(String what, Runnable onDelete) {
        getStyleClass().add("text-button");
        setMinWidth(110);
        reset(what, onDelete);
        focusedProperty().addListener((obs, before, focused) -> {
            if (!focused) {
                reset(what, onDelete);
            }
        });
    }

    private void reset(String what, Runnable onDelete) {
        getStyleClass().remove("danger");
        setText("BORRAR");
        setAccessibleText("Borrar " + what);
        setOnAction(event -> askToConfirm(what, onDelete));
    }

    private void askToConfirm(String what, Runnable onDelete) {
        getStyleClass().add("danger");
        setText("SÍ, BORRAR");
        setAccessibleText("Confirmar: borrar " + what);
        setOnAction(event -> onDelete.run());
    }
}
