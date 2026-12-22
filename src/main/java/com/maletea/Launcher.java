package com.maletea;

import javafx.application.Application;

/**
 * Entry point that does not extend Application, so the app also starts
 * from a plain classpath (IntelliJ run config or fat JAR) without module-info.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
