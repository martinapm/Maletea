package com.maletea.front.controller.user;

import com.maletea.model.Template;
import com.maletea.front.util.Navigator;
import com.maletea.front.util.Photos;
import com.maletea.front.util.Session;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class TemplatesController {

    @FXML private StackPane hero;
    @FXML private VBox templatesBox;

    @FXML
    private void initialize() {
        Photos.round(hero);
        refresh();
    }

    private void refresh() {
        templatesBox.getChildren().clear();
        List<Template> templates = Session.trips().getTemplates();
        for (Template template : templates) {
            templatesBox.getChildren().add(createRow(template));
        }
        if (templates.isEmpty()) {
            Label empty = new Label("Todavía no tienes plantillas. Abre la lista de un viaje y guárdala como plantilla.");
            empty.getStyleClass().add("empty");
            empty.setWrapText(true);
            templatesBox.getChildren().add(empty);
        }
    }

    private HBox createRow(Template template) {
        Label name = new Label(template.name());
        name.getStyleClass().add("template-name");
        int size = template.items().size();
        Label details = new Label(template.type().getLabel() + ", " + size + (size == 1 ? " cosa" : " cosas"));
        details.getStyleClass().add("field-label");
        VBox texts = new VBox(name, details);
        texts.setMinWidth(0);
        HBox.setHgrow(texts, Priority.ALWAYS);

        Button use = new Button("USAR EN UN VIAJE");
        use.getStyleClass().add("secondary");
        use.setAccessibleText("Usar la plantilla " + template.name() + " en un viaje");
        use.setMinWidth(Button.USE_PREF_SIZE);
        use.setOnAction(event -> Navigator.showNewTrip(template));

        Button delete = new Button();
        delete.getStyleClass().add("text-button");
        delete.setMinWidth(110);
        askBeforeDeleting(delete, template);
        delete.focusedProperty().addListener((obs, before, focused) -> {
            if (!focused) {
                askBeforeDeleting(delete, template);
            }
        });

        HBox row = new HBox(20, texts, use, delete);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("template-row");
        return row;
    }

    /** El primer clic pide confirmación en el mismo botón y el segundo borra. Si se va a otro sitio, vuelve a empezar. */
    private void askBeforeDeleting(Button delete, Template template) {
        delete.getStyleClass().remove("danger");
        delete.setText("BORRAR");
        delete.setAccessibleText("Borrar la plantilla " + template.name());
        delete.setOnAction(event -> {
            delete.getStyleClass().add("danger");
            delete.setText("SÍ, BORRAR");
            delete.setAccessibleText("Confirmar: borrar la plantilla " + template.name());
            delete.setOnAction(confirm -> {
                Session.trips().deleteTemplate(template);
                refresh();
            });
        });
    }
}
