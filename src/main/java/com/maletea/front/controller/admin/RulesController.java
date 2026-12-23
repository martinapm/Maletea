package com.maletea.front.controller.admin;

import com.maletea.front.util.DeleteButton;
import com.maletea.front.util.Navigator;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import com.maletea.model.ItemRule;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Elementos predeterminados: lo que la aplicación mete en cada lista según el viaje. */
public class RulesController {

    @FXML private StackPane hero;
    @FXML private VBox categoriesBox;
    @FXML private VBox rulesBox;

    private final Map<String, ToggleButton> categoryButtons = new LinkedHashMap<>();
    private String category;

    @FXML
    private void initialize() {
        Photos.round(hero);
        for (String name : Session.rules().getCategories()) {
            ToggleButton button = new ToggleButton();
            button.getStyleClass().setAll("category");
            button.setOnAction(event -> showCategory(name));
            categoryButtons.put(name, button);
            categoriesBox.getChildren().add(button);
        }
        showCategory(categoryButtons.keySet().iterator().next());
    }

    public void showCategory(String name) {
        category = name;
        categoryButtons.forEach((key, button) -> button.setSelected(key.equals(name)));
        refresh();
    }

    private void refresh() {
        rulesBox.getChildren().clear();
        List<ItemRule> rules = rulesOf(category);
        for (ItemRule rule : rules) {
            rulesBox.getChildren().add(createRow(rule));
        }
        if (rules.isEmpty()) {
            Label empty = new Label("Aquí todavía no hay nada.");
            empty.getStyleClass().add("empty");
            rulesBox.getChildren().add(empty);
        }
        categoryButtons.forEach((name, button) -> button.setText(name + "  " + rulesOf(name).size()));
    }

    private static List<ItemRule> rulesOf(String category) {
        return Session.rules().getRules().stream().filter(rule -> rule.category().equals(category)).toList();
    }

    private HBox createRow(ItemRule rule) {
        Label name = new Label(rule.name());
        Label summary = new Label(rule.getSummary());
        summary.getStyleClass().add("field-label");
        VBox texts = new VBox(2, name, summary);
        texts.setMinWidth(0);
        HBox.setHgrow(texts, Priority.ALWAYS);

        Button edit = new Button("EDITAR");
        edit.getStyleClass().add("text-button");
        edit.setAccessibleText("Editar " + rule.name());
        edit.setMinWidth(Button.USE_PREF_SIZE);
        edit.setOnAction(event -> Navigator.showRule(rule));
        Button delete = new DeleteButton(rule.name(), () -> {
            Session.rules().deleteRule(rule);
            refresh();
        });

        HBox row = new HBox(20, texts, edit, delete);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("item-row");
        return row;
    }

    @FXML
    private void newRule() {
        Navigator.showNewRule(category);
    }
}
