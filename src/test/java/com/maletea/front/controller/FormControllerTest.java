package com.maletea.front.controller;

import com.maletea.front.util.Navigator;
import com.maletea.front.util.Session;
import com.maletea.model.Role;
import com.maletea.model.User;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Carga cada formulario de verdad y comprueba lo que hereda de FormController. */
class FormControllerTest {

    /** Arranca JavaFX y entra como administrador, porque el menú de sus pantallas necesita un usuario. */
    @BeforeAll
    static void startJavaFx() throws Exception {
        CompletableFuture<Void> ready = new CompletableFuture<>();
        Platform.startup(() -> {
            try {
                Navigator.init(new Stage());
                Session.start(new User("Admin", "admin@maletea.es", Role.ADMIN));
                ready.complete(null);
            } catch (Throwable e) {
                ready.completeExceptionally(e);
            }
        });
        ready.get(30, TimeUnit.SECONDS);
    }

    @AfterAll
    static void stopJavaFx() {
        Platform.exit();
    }

    @ParameterizedTest
    @ValueSource(strings = {"auth/login.fxml", "auth/register.fxml", "admin/categories.fxml", "admin/rule-form.fxml",
            "admin/user-form.fxml"})
    void everyFormInheritsThePhotoAndTheErrorMessage(String view) {
        FXMLLoader loader = Navigator.loader(view);
        Navigator.load(loader);
        FormController controller = assertInstanceOf(FormController.class, loader.getController());
        Label error = (Label) loader.getNamespace().get("errorLabel");

        assertNotNull(controller.getPhoto().getClip(), "La superclase redondea la foto");
        assertFalse(error.isVisible());

        controller.showError("Escribe un nombre.");
        assertEquals("Escribe un nombre.", error.getText());
        assertTrue(error.isVisible() && error.isManaged());

        controller.showError("");
        assertFalse(error.isVisible() || error.isManaged());
    }
}
