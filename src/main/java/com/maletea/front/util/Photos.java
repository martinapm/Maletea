package com.maletea.front.util;

import com.maletea.model.TripType;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

/** Ayudas para los paneles con foto. Las fotos se eligen por clase CSS en maletea.css. */
public final class Photos {

    private static final double CORNER = 14;

    private Photos() {
    }

    /** Pone en el panel la foto del tipo de viaje y quita la que hubiera. */
    public static void show(Region panel, TripType type) {
        for (TripType each : TripType.values()) {
            panel.getStyleClass().remove(each.getStyleClass());
        }
        panel.getStyleClass().add(type.getStyleClass());
    }

    /** Redondea las esquinas. Hace falta un recorte porque el CSS de JavaFX no redondea las imágenes de fondo. */
    public static void round(Region panel) {
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(panel.widthProperty());
        clip.heightProperty().bind(panel.heightProperty());
        clip.setArcWidth(CORNER * 2);
        clip.setArcHeight(CORNER * 2);
        panel.setClip(clip);
    }
}
