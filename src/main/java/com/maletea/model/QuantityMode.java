package com.maletea.model;

/** Cómo se calcula la cantidad de un elemento en cada viaje. */
public enum QuantityMode {
    PER_TRIP("Por viaje"),
    PER_PERSON("Por persona"),
    PER_DAY("Por persona y día");

    /** En los viajes largos se lava la ropa: a partir de estos días no se añaden más mudas. */
    public static final int MAX_DAYS = 7;

    private final String label;

    QuantityMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public int calculate(int amount, int days, int people) {
        return switch (this) {
            case PER_TRIP -> amount;
            case PER_PERSON -> amount * people;
            case PER_DAY -> amount * people * Math.min(days, MAX_DAYS);
        };
    }
}
