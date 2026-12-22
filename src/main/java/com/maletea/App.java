package com.maletea;

import com.maletea.front.util.Navigator;
import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        loadFonts();
        stage.setTitle("Maletea");
        stage.setMinWidth(920);
        stage.setMinHeight(640);
        Navigator.init(stage);
        Navigator.showLogin();
        stage.show();
    }

    private void loadFonts() {
        for (String file : new String[]{"InstrumentSans-Regular", "InstrumentSans-Medium", "InstrumentSerif-Italic"}) {
            Font.loadFont(App.class.getResourceAsStream("front/fonts/" + file + ".ttf"), 14);
        }
    }
}
