package com.maletea.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Trip {

    private static final Locale SPANISH = Locale.of("es");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d 'de' MMMM", SPANISH);
    private static final DateTimeFormatter DAY_AND_YEAR = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", SPANISH);

    private final String destination;
    private final LocalDate departure;
    private final int days;
    private final int people;
    private final TripType type;
    private final Season season;
    private final List<Item> items = new ArrayList<>();

    public Trip(String destination, LocalDate departure, int days, int people, TripType type, Season season) {
        this.destination = destination;
        this.departure = departure;
        this.days = days;
        this.people = people;
        this.type = type;
        this.season = season;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getDeparture() {
        return departure;
    }

    /** Un viaje ha pasado cuando ya ha terminado su último día. */
    public boolean isPast() {
        return departure.plusDays(days - 1).isBefore(LocalDate.now());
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

    /** Categorías que tienen algún elemento, en el orden de la lista. */
    public List<String> getCategories() {
        return items.stream().map(Item::getCategory).distinct().toList();
    }

    public List<Item> getItemsOf(String category) {
        return items.stream().filter(item -> item.getCategory().equals(category)).toList();
    }

    /** Resumen para mostrar bajo el destino: "12 de julio, 7 días, 2 personas". */
    public String getSummary() {
        return summary(departure, days, people);
    }

    public static String summary(LocalDate departure, int days, int people) {
        // El año solo se escribe si no es el actual.
        DateTimeFormatter format = departure.getYear() == LocalDate.now().getYear() ? DAY : DAY_AND_YEAR;
        return departure.format(format) + ", "
                + days + (days == 1 ? " día, " : " días, ")
                + people + (people == 1 ? " persona" : " personas");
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
