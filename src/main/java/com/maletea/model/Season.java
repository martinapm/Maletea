package com.maletea.model;

public enum Season {
    SPRING("Primavera"),
    SUMMER("Verano"),
    AUTUMN("Otoño"),
    WINTER("Invierno");

    private final String label;

    Season(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
