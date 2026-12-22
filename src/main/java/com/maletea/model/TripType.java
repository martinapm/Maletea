package com.maletea.model;

public enum TripType {
    BEACH("Playa", "photo-beach"),
    CITY("Ciudad", "photo-city"),
    MOUNTAIN("Montaña", "photo-mountain");

    private final String label;
    private final String styleClass;

    TripType(String label, String styleClass) {
        this.label = label;
        this.styleClass = styleClass;
    }

    public String getLabel() {
        return label;
    }

    /** Clase CSS con la foto de este tipo de viaje. */
    public String getStyleClass() {
        return styleClass;
    }
}
