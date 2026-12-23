package com.maletea.front.controller;

import com.maletea.front.util.Photos;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;

/** Lo que tienen en común las pantallas con formulario: una foto y un mensaje de error. */
public abstract class FormController {

    @FXML private Label errorLabel;

    /** La foto de la pantalla. Cada formulario tiene la suya. */
    protected abstract Region getPhoto();

    /** Si una pantalla tiene algo más que preparar, lo hace después de llamar a este método. */
    @FXML
    protected void initialize() {
        Photos.round(getPhoto());
    }

    /** Enseña el mensaje, o lo esconde si está vacío. Es igual en todos los formularios. */
    protected final void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(!message.isEmpty());
        errorLabel.setManaged(!message.isEmpty());
    }
}
