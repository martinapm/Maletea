package com.maletea.front.controller.user;

import com.maletea.front.util.Navigator;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import com.maletea.front.util.TripStats;
import com.maletea.model.Trip;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** Viajes que ya han terminado, con un par de gráficos. */
public class HistoryController {

    private static final int MAX_FORGOTTEN = 5;
    private static final double BAR_HEIGHT = 16;
    private static final double ROW_HEIGHT = 34;

    @FXML private StackPane hero;
    @FXML private Label summaryLabel;
    @FXML private HBox chartsBox;
    @FXML private VBox typeBox;
    @FXML private VBox forgottenBox;
    @FXML private VBox tripsBox;

    @FXML
    private void initialize() {
        Photos.round(hero);
        List<Trip> trips = Session.trips().getTrips().stream()
                .filter(Trip::isPast)
                .sorted(Comparator.comparing(Trip::getDeparture).reversed())
                .toList();
        if (trips.isEmpty()) {
            summaryLabel.setText("Aquí verás tus viajes cuando terminen.");
            chartsBox.setVisible(false);
            chartsBox.setManaged(false);
            return;
        }
        int days = TripStats.totalDays(trips);
        summaryLabel.setText(trips.size() + (trips.size() == 1 ? " viaje, " : " viajes, ")
                + days + (days == 1 ? " día fuera" : " días fuera"));
        typeBox.getChildren().add(createChart(TripStats.tripsByType(trips)));

        Map<String, Long> forgotten = TripStats.mostForgotten(trips, MAX_FORGOTTEN);
        if (forgotten.isEmpty()) {
            Label none = new Label("Nada: siempre lo has guardado todo.");
            none.getStyleClass().add("empty");
            forgottenBox.getChildren().add(none);
        } else {
            forgottenBox.getChildren().add(createChart(forgotten));
        }
        trips.forEach(trip -> tripsBox.getChildren().add(createRow(trip)));
    }

    /** Barras horizontales con el número al final, así no hace falta eje de cantidades. */
    private BarChart<Number, String> createChart(Map<String, Long> values) {
        long max = Collections.max(values.values());
        // El margen a la derecha deja sitio para el número de la barra más larga.
        NumberAxis amounts = new NumberAxis(0, max * 1.15, max);
        amounts.setTickLabelsVisible(false);
        amounts.setTickMarkVisible(false);
        amounts.setMinorTickVisible(false);
        amounts.setOpacity(0);
        CategoryAxis names = new CategoryAxis();
        names.setTickMarkVisible(false);

        XYChart.Series<Number, String> series = new XYChart.Series<>();
        // JavaFX pinta la primera categoría abajo: se da la vuelta para que la mayor quede arriba.
        List<String> order = new ArrayList<>(values.keySet());
        Collections.reverse(order);
        for (String name : order) {
            series.getData().add(new XYChart.Data<>(values.get(name), name));
        }

        BarChart<Number, String> chart = new BarChart<>(amounts, names);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setVerticalGridLinesVisible(false);
        chart.setHorizontalGridLinesVisible(false);
        chart.setAlternativeRowFillVisible(false);
        chart.setCategoryGap(ROW_HEIGHT - BAR_HEIGHT);
        chart.setBarGap(0);
        double height = values.size() * ROW_HEIGHT + 30;
        chart.setMinHeight(height);
        chart.setPrefHeight(height);
        chart.setMaxHeight(height);
        chart.setMinWidth(0);
        chart.getData().add(series);
        for (XYChart.Data<Number, String> data : series.getData()) {
            addValue(data);
        }
        return chart;
    }

    private void addValue(XYChart.Data<Number, String> data) {
        long amount = data.getXValue().longValue();
        String text = data.getYValue() + ": " + amount + (amount == 1 ? " viaje" : " viajes");
        StackPane bar = (StackPane) data.getNode();
        Label value = new Label(String.valueOf(amount));
        value.getStyleClass().add("bar-value");
        value.setMinWidth(Region.USE_PREF_SIZE);
        value.setManaged(false);
        // Va fuera de la barra, justo después de su final.
        bar.layoutBoundsProperty().addListener((obs, before, now) -> {
            value.autosize();
            value.relocate(now.getWidth() + 8, (now.getHeight() - value.getHeight()) / 2);
        });
        bar.getChildren().add(value);
        Tooltip.install(bar, new Tooltip(text));
    }

    private HBox createRow(Trip trip) {
        Label destination = new Label(trip.getDestination());
        destination.getStyleClass().add("template-name");
        Label details = new Label(trip.getSummary());
        details.getStyleClass().add("field-label");
        VBox texts = new VBox(destination, details);
        texts.setMinWidth(0);
        HBox.setHgrow(texts, Priority.ALWAYS);

        Label progress = new Label(trip.getProgressText());
        progress.setMinWidth(Region.USE_PREF_SIZE);
        Button open = new Button("VER LA LISTA");
        open.getStyleClass().add("secondary");
        open.setAccessibleText("Ver la lista de " + trip.getDestination());
        open.setMinWidth(Region.USE_PREF_SIZE);
        open.setOnAction(event -> Navigator.showPackingList(trip));

        HBox row = new HBox(28, texts, progress, open);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("template-row");
        return row;
    }
}
