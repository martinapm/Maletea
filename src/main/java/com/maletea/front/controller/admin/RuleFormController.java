package com.maletea.front.controller.admin;

import com.maletea.front.util.Navigator;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import com.maletea.model.ItemRule;
import com.maletea.model.QuantityMode;
import com.maletea.model.Season;
import com.maletea.model.TripType;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Crear o editar un elemento predeterminado. */
public class RuleFormController {

    /** Viaje con el que se enseña un ejemplo de la cantidad. */
    private static final int EXAMPLE_DAYS = 5;
    private static final int EXAMPLE_PEOPLE = 2;

    @FXML private StackPane hero;
    @FXML private Label nameLabel;
    @FXML private Label exampleLabel;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> categoryBox;
    @FXML private Spinner<Integer> amountSpinner;
    @FXML private HBox modeBox;
    @FXML private HBox typeBox;
    @FXML private HBox seasonBox;
    @FXML private Label errorLabel;

    private final ToggleGroup modeGroup = new ToggleGroup();
    private final Map<TripType, ToggleButton> typeButtons = new LinkedHashMap<>();
    private final Map<Season, ToggleButton> seasonButtons = new LinkedHashMap<>();

    /** Elemento que se está editando, o null si es nuevo. */
    private ItemRule rule;

    @FXML
    private void initialize() {
        Photos.round(hero);
        categoryBox.getItems().setAll(Session.rules().getCategories());
        for (QuantityMode mode : QuantityMode.values()) {
            RadioButton button = new RadioButton(mode.getLabel());
            button.getStyleClass().add("option");
            button.setToggleGroup(modeGroup);
            button.setUserData(mode);
            modeBox.getChildren().add(button);
        }
        for (TripType type : TripType.values()) {
            typeButtons.put(type, addOption(typeBox, type.getLabel()));
        }
        for (Season season : Season.values()) {
            seasonButtons.put(season, addOption(seasonBox, season.getLabel()));
        }
        modeGroup.selectToggle(modeGroup.getToggles().getFirst());

        nameField.textProperty().addListener((obs, before, now) -> updatePreview());
        amountSpinner.valueProperty().addListener((obs, before, now) -> updatePreview());
        modeGroup.selectedToggleProperty().addListener((obs, before, now) -> updatePreview());
        updatePreview();
    }

    /** Botón que se puede marcar junto a otros. Al principio están todos marcados. */
    private ToggleButton addOption(HBox box, String text) {
        ToggleButton button = new ToggleButton(text);
        button.getStyleClass().setAll("option");
        button.setSelected(true);
        box.getChildren().add(button);
        return button;
    }

    /** Elemento nuevo en esa categoría. */
    public void setCategory(String category) {
        categoryBox.setValue(category);
    }

    public void setRule(ItemRule rule) {
        this.rule = rule;
        nameField.setText(rule.name());
        categoryBox.setValue(rule.category());
        amountSpinner.getValueFactory().setValue(rule.amount());
        modeGroup.getToggles().forEach(toggle -> toggle.setSelected(toggle.getUserData() == rule.mode()));
        typeButtons.forEach((type, button) -> button.setSelected(rule.types().contains(type)));
        seasonButtons.forEach((season, button) -> button.setSelected(rule.seasons().contains(season)));
    }

    private QuantityMode selectedMode() {
        return (QuantityMode) modeGroup.getSelectedToggle().getUserData();
    }

    private static <T> Set<T> selected(Map<T, ToggleButton> buttons) {
        return buttons.keySet().stream().filter(key -> buttons.get(key).isSelected()).collect(Collectors.toSet());
    }

    private void updatePreview() {
        String name = nameField.getText().trim();
        nameLabel.setText(name.isEmpty() ? "Nuevo elemento" : name);
        if (modeGroup.getSelectedToggle() != null) {
            int quantity = selectedMode().calculate(amountSpinner.getValue(), EXAMPLE_DAYS, EXAMPLE_PEOPLE);
            exampleLabel.setText("En un viaje de " + EXAMPLE_DAYS + " días y " + EXAMPLE_PEOPLE
                    + " personas: " + quantity);
        }
    }

    @FXML
    private void save() {
        String name = nameField.getText().trim();
        Set<TripType> types = selected(typeButtons);
        Set<Season> seasons = selected(seasonButtons);
        if (name.isEmpty()) {
            showError("Escribe un nombre.");
            nameField.requestFocus();
            return;
        }
        if (types.isEmpty()) {
            showError("Elige al menos un tipo de viaje.");
            return;
        }
        if (seasons.isEmpty()) {
            showError("Elige al menos una época del año.");
            return;
        }
        ItemRule newRule = new ItemRule(name, categoryBox.getValue(), types, seasons,
                selectedMode(), amountSpinner.getValue());
        if (rule == null) {
            Session.rules().addRule(newRule);
        } else {
            Session.rules().replaceRule(rule, newRule);
        }
        Navigator.showRules(newRule.category());
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    @FXML
    private void cancel() {
        Navigator.showRules(rule == null ? categoryBox.getValue() : rule.category());
    }
}
