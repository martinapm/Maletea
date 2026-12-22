package com.maletea.model;

import java.time.LocalDate;

public enum Season {
    SPRING("Primavera"),
    SUMMER("Verano"),
    AUTUMN("Otoño"),
    WINTER("Invierno");

    private final String label;

    Season(String label) {
        this.label = label;
    }

    /** Época que toca en España en esa fecha, por meses completos. */
    public static Season of(LocalDate date) {
        return switch (date.getMonthValue()) {
            case 3, 4, 5 -> SPRING;
            case 6, 7, 8 -> SUMMER;
            case 9, 10, 11 -> AUTUMN;
            default -> WINTER;
        };
    }

    public String getLabel() {
        return label;
    }
}
