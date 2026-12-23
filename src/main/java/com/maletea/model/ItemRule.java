package com.maletea.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Un elemento predeterminado: en qué viajes se mete y en qué cantidad. */
public record ItemRule(String name, String category, Set<TripType> types, Set<Season> seasons,
                       QuantityMode mode, int amount) {

    public boolean appliesTo(Trip trip) {
        return types.contains(trip.getType()) && seasons.contains(trip.getSeason());
    }

    public Item createItem(Trip trip) {
        return new Item(name, category, mode.calculate(amount, trip.getDays(), trip.getPeople()));
    }

    /** Resumen para mostrar: "Playa, verano. 2 por persona". */
    public String getSummary() {
        List<String> when = new ArrayList<>();
        if (types.size() < TripType.values().length) {
            when.add(join(types.stream().sorted().map(TripType::getLabel).toList()));
        }
        if (seasons.size() < Season.values().length) {
            when.add(join(seasons.stream().sorted().map(Season::getLabel).toList()));
        }
        String trips = when.isEmpty() ? "todos los viajes" : String.join(", ", when).toLowerCase();
        return Character.toUpperCase(trips.charAt(0)) + trips.substring(1) + ". "
                + amount + " " + mode.getLabel().toLowerCase();
    }

    /** Une con comas y una "o" al final, que cambia a "u" delante de otoño. */
    private static String join(List<String> words) {
        if (words.size() == 1) {
            return words.getFirst();
        }
        String last = words.getLast();
        return String.join(", ", words.subList(0, words.size() - 1)) + (last.startsWith("O") ? " u " : " o ") + last;
    }
}
