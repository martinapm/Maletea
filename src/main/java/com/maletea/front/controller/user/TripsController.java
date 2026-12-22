package com.maletea.front.controller.user;

import com.maletea.model.Trip;
import com.maletea.front.util.Navigator;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;

/** El próximo viaje ocupa la foto grande y los demás van debajo, de dos en dos. */
public class TripsController {

    private static final int COLUMNS = 2;

    @FXML private StackPane hero;
    @FXML private Label destinationLabel;
    @FXML private Label summaryLabel;
    @FXML private Label progressLabel;
    @FXML private Button heroButton;
    @FXML private GridPane tilesGrid;

    @FXML
    private void initialize() {
        Photos.round(hero);
        List<Trip> trips = Session.trips().getTrips().stream()
                .filter(trip -> !trip.isPast())
                .sorted(Comparator.comparing(Trip::getDeparture))
                .toList();
        // Sin viajes se queda el texto de bienvenida que ya trae el FXML.
        if (!trips.isEmpty()) {
            showHero(trips.getFirst());
        }
        for (int i = 1; i < trips.size(); i++) {
            tilesGrid.add(createTile(trips.get(i)), (i - 1) % COLUMNS, (i - 1) / COLUMNS);
        }
    }

    private void showHero(Trip trip) {
        Photos.show(hero, trip.getType());
        destinationLabel.setText(trip.getDestination());
        summaryLabel.setText(trip.getSummary());
        progressLabel.setText(trip.getProgressText());
        heroButton.setText("VER LA LISTA");
        heroButton.setOnAction(event -> Navigator.showPackingList(trip));
    }

    /** Toda la foto es un botón, para que también se pueda abrir con el teclado. */
    private Button createTile(Trip trip) {
        Label destination = new Label(trip.getDestination());
        destination.getStyleClass().add("tile-title");
        Label link = new Label("VER LA LISTA");
        link.getStyleClass().add("underlined");
        link.setMinWidth(Region.USE_PREF_SIZE);

        VBox texts = new VBox(destination, new Label(trip.getSummary()));
        texts.setAlignment(Pos.BOTTOM_LEFT);
        HBox.setHgrow(texts, Priority.ALWAYS);
        HBox content = new HBox(16, texts, link);
        content.setAlignment(Pos.BOTTOM_LEFT);
        content.getStyleClass().add("tile-content");

        Button tile = new Button();
        tile.setGraphic(content);
        tile.getStyleClass().setAll("tile");
        tile.setMaxWidth(Double.MAX_VALUE);
        content.prefWidthProperty().bind(tile.widthProperty());
        Photos.show(tile, trip.getType());
        Photos.round(tile);
        tile.setAccessibleText("Ver la lista de " + trip.getDestination());
        tile.setOnAction(event -> Navigator.showPackingList(trip));
        return tile;
    }

    @FXML
    private void newTrip() {
        Navigator.showNewTrip();
    }
}
