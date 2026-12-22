package com.maletea.front.controller.user;

import com.maletea.model.Season;
import com.maletea.model.Template;
import com.maletea.model.Trip;
import com.maletea.model.TripType;
import com.maletea.front.util.Navigator;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.time.LocalDate;

public class NewTripController {

    @FXML private TextField destinationField;
    @FXML private Label destinationError;
    @FXML private DatePicker departurePicker;
    @FXML private Spinner<Integer> daysSpinner;
    @FXML private Spinner<Integer> peopleSpinner;
    @FXML private HBox typeBox;
    @FXML private HBox seasonBox;
    @FXML private StackPane hero;
    @FXML private Label destinationLabel;
    @FXML private Label summaryLabel;

    @FXML private Label templateLabel;

    /** Con cuántos días de antelación se propone la salida. */
    private static final int DEFAULT_DAYS_AHEAD = 7;

    /** Plantilla elegida, o null si la lista se genera con las reglas. */
    private Template template;
    private final ToggleGroup typeGroup = new ToggleGroup();
    private final ToggleGroup seasonGroup = new ToggleGroup();

    @FXML
    private void initialize() {
        Photos.round(hero);
        for (TripType type : TripType.values()) {
            addOption(typeBox, typeGroup, type.getLabel(), type);
        }
        for (Season season : Season.values()) {
            addOption(seasonBox, seasonGroup, season.getLabel(), season);
        }
        typeGroup.selectToggle(typeGroup.getToggles().getFirst());
        initializeDeparture();

        destinationField.textProperty().addListener((obs, before, now) -> {
            showDestinationError(false);
            updatePreview();
        });
        departurePicker.valueProperty().addListener((obs, before, now) -> {
            selectSeason(Season.of(now));
            updatePreview();
        });
        daysSpinner.valueProperty().addListener((obs, before, now) -> updatePreview());
        peopleSpinner.valueProperty().addListener((obs, before, now) -> updatePreview());
        typeGroup.selectedToggleProperty().addListener((obs, before, now) -> updatePreview());
        updatePreview();
    }

    public void setTemplate(Template template) {
        this.template = template;
        templateLabel.setText("La lista saldrá de tu plantilla «" + template.name() + "».");
        templateLabel.setVisible(true);
        templateLabel.setManaged(true);
        for (Toggle toggle : typeGroup.getToggles()) {
            if (toggle.getUserData() == template.type()) {
                typeGroup.selectToggle(toggle);
            }
        }
    }

    /** Propone una fecha y no deja elegir días que ya han pasado. */
    private void initializeDeparture() {
        LocalDate today = LocalDate.now();
        departurePicker.setValue(today.plusDays(DEFAULT_DAYS_AHEAD));
        departurePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(today));
            }
        });
        selectSeason(Season.of(departurePicker.getValue()));
    }

    /** La época sale de la fecha, pero se puede cambiar: en otro país puede ser distinta. */
    private void selectSeason(Season season) {
        seasonGroup.selectToggle(seasonGroup.getToggles().get(season.ordinal()));
    }

    private void addOption(HBox box, ToggleGroup group, String text, Object value) {
        RadioButton option = new RadioButton(text);
        option.getStyleClass().add("option");
        option.setToggleGroup(group);
        option.setUserData(value);
        box.getChildren().add(option);
    }

    private TripType selectedType() {
        return (TripType) typeGroup.getSelectedToggle().getUserData();
    }

    private Season selectedSeason() {
        return (Season) seasonGroup.getSelectedToggle().getUserData();
    }

    /** La foto y los textos de arriba van cambiando según lo que se elige. */
    private void updatePreview() {
        String destination = destinationField.getText().trim();
        destinationLabel.setText(destination.isEmpty() ? "¿Adónde vas?" : destination);
        summaryLabel.setText(Trip.summary(departurePicker.getValue(), daysSpinner.getValue(), peopleSpinner.getValue()));
        Photos.show(hero, selectedType());
    }

    private void showDestinationError(boolean visible) {
        destinationError.setVisible(visible);
        destinationError.setManaged(visible);
    }

    @FXML
    private void createTrip() {
        String destination = destinationField.getText().trim();
        if (destination.isEmpty()) {
            showDestinationError(true);
            destinationField.requestFocus();
            return;
        }
        Trip trip = new Trip(destination, departurePicker.getValue(), daysSpinner.getValue(),
                peopleSpinner.getValue(), selectedType(), selectedSeason());
        if (template == null) {
            Session.trips().createTrip(trip);
        } else {
            Session.trips().createTrip(trip, template);
        }
        Navigator.showPackingList(trip);
    }

    @FXML
    private void cancel() {
        Navigator.showTrips();
    }
}
