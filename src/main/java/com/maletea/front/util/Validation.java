package com.maletea.front.util;

/** Comprobaciones de los datos que escribe el usuario. */
public final class Validation {

    public static final int MIN_PASSWORD_LENGTH = 8;

    private Validation() {
    }

    public static boolean isEmail(String text) {
        return text.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    }
}
