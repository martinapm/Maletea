package com.maletea.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Trip {

    private final String destination;
    private final int days;
    private final int people;
    private final TripType type;
    private final Season season;
    private final List<Item> items = new ArrayList<>();

    public Trip(String destination, int days, int people, TripType type, Season season) {
        this.destination = destination;
        this.days = days;
        this.people = people;
        this.type = type;
        this.season = season;
    }

    public String getDestination() {
        return destination;
    }

    public int getDays() {
        return days;
    }

    public int getPeople() {
        return people;
    }

    public TripType getType() {
        return type;
    }

    public Season getSeason() {
        return season;
    }

    public List<Item> getItems() {
        return items;
    }

    /** Resumen para mostrar bajo el destino: "7 días, 2 personas, verano". */
    public String getSummary() {
        return summary(days, people, season);
    }

    public static String summary(int days, int people, Season season) {
        return days + (days == 1 ? " día, " : " días, ")
                + people + (people == 1 ? " persona, " : " personas, ")
                + season.getLabel().toLowerCase(Locale.ROOT);
    }

    /** Progreso para mostrar: "9 de 18 guardados". */
    public String getProgressText() {
        return getPackedCount() + " de " + items.size() + " guardados";
    }

    public long getPackedCount() {
        return items.stream().filter(Item::isPacked).count();
    }

    /** Progreso entre 0 y 1. Una lista vacía cuenta como 0. */
    public double getProgress() {
        return items.isEmpty() ? 0 : (double) getPackedCount() / items.size();
    }
}
