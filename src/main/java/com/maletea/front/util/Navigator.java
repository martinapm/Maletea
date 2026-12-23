package com.maletea.front.util;

import com.maletea.App;
import com.maletea.front.controller.admin.RuleFormController;
import com.maletea.front.controller.admin.RulesController;
import com.maletea.front.controller.user.NewTripController;
import com.maletea.front.controller.user.PackingListController;
import com.maletea.model.ItemRule;
import com.maletea.model.Template;
import com.maletea.model.Trip;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Cambia de pantalla. Los controladores lo usan para no cargar FXML por su cuenta. */
public final class Navigator {

    private static Scene scene;

    private Navigator() {
    }

    public static void init(Stage stage) {
        scene = new Scene(new Pane(), 1080, 720);
        scene.getStylesheets().add(App.class.getResource("front/css/maletea.css").toExternalForm());
        stage.setScene(scene);
    }

    public static void showLogin() {
        show("auth/login.fxml");
    }

    public static void showRegister() {
        show("auth/register.fxml");
    }

    public static void showTrips() {
        show("user/trips.fxml");
    }

    public static void showNewTrip() {
        show("user/new-trip.fxml");
    }

    /** Nuevo viaje que copiará los elementos de una plantilla. */
    public static void showNewTrip(Template template) {
        NewTripController controller = show("user/new-trip.fxml");
        controller.setTemplate(template);
    }

    public static void showTemplates() {
        show("user/templates.fxml");
    }

    public static void showHistory() {
        show("user/history.fxml");
    }

    public static void showPackingList(Trip trip) {
        PackingListController controller = show("user/packing-list.fxml");
        controller.setTrip(trip);
    }

    public static void showRules() {
        show("admin/rules.fxml");
    }

    /** Elementos predeterminados, con una categoría ya elegida. */
    public static void showRules(String category) {
        RulesController controller = show("admin/rules.fxml");
        controller.showCategory(category);
    }

    public static void showNewRule(String category) {
        RuleFormController controller = show("admin/rule-form.fxml");
        controller.setCategory(category);
    }

    public static void showRule(ItemRule rule) {
        RuleFormController controller = show("admin/rule-form.fxml");
        controller.setRule(rule);
    }

    public static void showCategories() {
        show("admin/categories.fxml");
    }

    public static void showUsers() {
        show("admin/users.fxml");
    }

    public static void showNewUser() {
        show("admin/user-form.fxml");
    }

    private static <T> T show(String view) {
        FXMLLoader loader = loader(view);
        scene.setRoot(load(loader));
        return loader.getController();
    }

    public static FXMLLoader loader(String view) {
        return new FXMLLoader(App.class.getResource("front/view/" + view));
    }

    public static Parent load(FXMLLoader loader) {
        try {
            return loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("No se ha podido cargar la pantalla " + loader.getLocation(), e);
        }
    }
}
