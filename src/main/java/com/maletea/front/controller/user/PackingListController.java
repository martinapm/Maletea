package com.maletea.front.controller.user;

import com.maletea.model.Item;
import com.maletea.model.Template;
import com.maletea.model.Trip;
import com.maletea.front.util.NameEditor;
import com.maletea.front.util.PdfExporter;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PackingListController {

    private static final int MAX_QUANTITY = 99;

    @FXML private StackPane hero;
    @FXML private Label destinationLabel;
    @FXML private Label summaryLabel;
    @FXML private Label progressLabel;
    @FXML private ProgressBar progressBar;
    @FXML private VBox categoriesBox;
    @FXML private CheckBox onlyMissingCheck;
    @FXML private VBox itemsBox;
    @FXML private TextField newItemField;
    @FXML private Button templateButton;
    @FXML private VBox templateForm;
    @FXML private TextField templateField;
    @FXML private Label messageLabel;

    private final Map<String, ToggleButton> categoryButtons = new LinkedHashMap<>();
    private String category;
    private Trip trip;

    @FXML
    private void initialize() {
        Photos.round(hero);
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
        // También las categorías que el viaje ya usaba, aunque el administrador las haya quitado o cambiado.
        Set<String> categories = new LinkedHashSet<>(Session.trips().getCategories());
        categories.addAll(trip.getCategories());
        for (String name : categories) {
            ToggleButton button = new ToggleButton();
            button.getStyleClass().setAll("category");
            button.setOnAction(event -> showCategory(name));
            categoryButtons.put(name, button);
            categoriesBox.getChildren().add(button);
        }
        Photos.show(hero, trip.getType());
        destinationLabel.setText(trip.getDestination());
        summaryLabel.setText(trip.getSummary());
        showCategory(categoryButtons.keySet().iterator().next());
    }

    private void showCategory(String name) {
        category = name;
        categoryButtons.forEach((key, button) -> button.setSelected(key.equals(name)));
        newItemField.setPromptText("Añadir algo a " + name.toLowerCase());
        refreshItems();
    }

    /** Vuelve a pintar los elementos de la categoría elegida. */
    @FXML
    private void refreshItems() {
        itemsBox.getChildren().clear();
        for (Item item : trip.getItemsOf(category)) {
            if (!onlyMissingCheck.isSelected() || !item.isPacked()) {
                itemsBox.getChildren().add(createRow(item));
            }
        }
        if (itemsBox.getChildren().isEmpty()) {
            Label empty = new Label(trip.getItemsOf(category).isEmpty()
                    ? "Aquí todavía no hay nada."
                    : "No falta nada de esta categoría.");
            empty.getStyleClass().add("empty");
            itemsBox.getChildren().add(empty);
        }
        refreshProgress();
    }

    private void refreshProgress() {
        progressLabel.setText(trip.getProgressText());
        progressBar.setProgress(trip.getProgress());
        categoryButtons.forEach((name, button) -> {
            List<Item> items = trip.getItemsOf(name);
            button.setText(name + "  " + items.stream().filter(Item::isPacked).count() + "/" + items.size());
        });
    }

    private HBox createRow(Item item) {
        CheckBox check = new CheckBox(item.getName());
        check.setSelected(item.isPacked());
        check.setOnAction(event -> {
            item.setPacked(check.isSelected());
            Session.trips().saveItems(trip);
            if (onlyMissingCheck.isSelected()) {
                refreshItems();
            } else {
                refreshProgress();
            }
        });

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        Label quantity = new Label();
        quantity.textProperty().bind(item.quantityProperty().asString());
        quantity.getStyleClass().add("quantity");
        Button less = rowButton("−", "Uno menos de " + item.getName());
        less.disableProperty().bind(item.quantityProperty().lessThanOrEqualTo(1));
        less.setOnAction(event -> changeQuantity(item, -1));
        Button more = rowButton("+", "Uno más de " + item.getName());
        more.disableProperty().bind(item.quantityProperty().greaterThanOrEqualTo(MAX_QUANTITY));
        more.setOnAction(event -> changeQuantity(item, 1));

        HBox row = new HBox(4);
        Button edit = rowButton("Editar", "Cambiar el nombre de " + item.getName());
        edit.getStyleClass().add("small");
        edit.setOnAction(event -> editName(item, row));

        Button remove = rowButton("Quitar", "Quitar " + item.getName() + " de la lista");
        remove.getStyleClass().addAll("small", "remove");
        remove.setOnAction(event -> {
            trip.getItems().remove(item);
            Session.trips().saveItems(trip);
            refreshItems();
        });

        row.getChildren().addAll(check, space, less, quantity, more, edit, remove);
        row.getStyleClass().add("item-row");
        return row;
    }

    /** Cambia la fila del elemento por un campo para escribir el nombre nuevo. */
    private void editName(Item item, HBox row) {
        NameEditor editor = new NameEditor(item.getName(), name -> {
            item.setName(name);
            Session.trips().saveItems(trip);
            refreshItems();
        }, this::refreshItems);
        itemsBox.getChildren().set(itemsBox.getChildren().indexOf(row), editor);
    }

    private Button rowButton(String text, String accessibleText) {
        Button button = new Button(text);
        button.getStyleClass().setAll("row-button");
        button.setAccessibleText(accessibleText);
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }

    private void changeQuantity(Item item, int change) {
        item.setQuantity(item.getQuantity() + change);
        Session.trips().saveItems(trip);
    }

    @FXML
    private void openTemplateForm() {
        setShown(templateButton, false);
        setShown(messageLabel, false);
        setShown(templateForm, true);
        templateField.setText(trip.getDestination());
        templateField.requestFocus();
        templateField.selectAll();
    }

    @FXML
    private void saveTemplate() {
        String name = templateField.getText().trim();
        if (name.isEmpty()) {
            showMessage("Escribe un nombre.", true);
            return;
        }
        if (Session.trips().getTemplates().stream().anyMatch(t -> t.name().equalsIgnoreCase(name))) {
            showMessage("Ya tienes una plantilla con ese nombre.", true);
            return;
        }
        Session.trips().saveTemplate(new Template(name, trip.getType(), trip.getItems()));
        setShown(templateForm, false);
        setShown(templateButton, true);
        showMessage("Guardada en Plantillas.", false);
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setText(message);
        messageLabel.getStyleClass().remove("error");
        if (error) {
            messageLabel.getStyleClass().add("error");
        }
        setShown(messageLabel, true);
    }

    private static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    @FXML
    private void exportPdf() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar la lista en PDF");
        chooser.setInitialFileName(PdfExporter.fileName(trip));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        File file = chooser.showSaveDialog(hero.getScene().getWindow());
        if (file != null) {
            exportPdf(file.toPath());
        }
    }

    private void exportPdf(Path file) {
        try {
            PdfExporter.export(trip, file);
            showMessage("PDF guardado.", false);
        } catch (IOException e) {
            showMessage("No se ha podido guardar. Si tienes abierto ese PDF, ciérralo y prueba otra vez.", true);
        }
    }

    @FXML
    private void addItem() {
        String name = newItemField.getText().trim();
        if (name.isEmpty()) {
            newItemField.requestFocus();
            return;
        }
        trip.getItems().add(new Item(name, category, 1));
        Session.trips().saveItems(trip);
        newItemField.clear();
        refreshItems();
    }
}
