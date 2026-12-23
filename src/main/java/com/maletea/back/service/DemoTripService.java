package com.maletea.back.service;

import com.maletea.model.ItemRule;
import com.maletea.model.Season;
import com.maletea.model.Template;
import com.maletea.model.Trip;
import com.maletea.model.TripType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * VIAJES DE EJEMPLO en memoria, para poder trabajar en las pantallas sin base de datos.
 */
public class DemoTripService implements TripService {

    private final RuleService rules;
    private final List<Trip> trips = new ArrayList<>();
    private final List<Template> templates = new ArrayList<>();

    public DemoTripService(RuleService rules) {
        this.rules = rules;
        // Viajes terminados, con lo que se quedó sin guardar en cada uno.
        LocalDate today = LocalDate.now();
        addPast(trip("Cádiz", today.minusMonths(17), 6, 2, TripType.BEACH), "Protector solar", "Batería externa");
        addPast(trip("Granada", today.minusMonths(13), 3, 2, TripType.CITY), "Tiritas", "Batería externa");
        addPast(trip("Picos de Europa", today.minusMonths(8), 4, 3, TripType.MOUNTAIN), "Tiritas", "Chubasquero");
        addPast(trip("Menorca", today.minusMonths(5), 7, 2, TripType.BEACH), "Batería externa", "Tarjeta sanitaria");
        addPast(trip("Roma", today.minusMonths(2), 4, 2, TripType.CITY), "Batería externa", "Tiritas");

        addExample(trip("Benasque", today.plusDays(80), 3, 4, TripType.MOUNTAIN), 0);
        addExample(trip("Lisboa", today.plusDays(45), 4, 1, TripType.CITY), 3);
        addExample(trip("Tenerife", today.plusDays(12), 7, 2, TripType.BEACH), 9);
        templates.add(new Template("Escapada de playa", TripType.BEACH, trips.get(0).getItems()));
        templates.add(new Template("Fin de semana en la nieve", TripType.MOUNTAIN, trips.get(2).getItems()));
    }

    private static Trip trip(String destination, LocalDate departure, int days, int people, TripType type) {
        return new Trip(destination, departure, days, people, type, Season.of(departure));
    }

    private void addPast(Trip trip, String... forgotten) {
        createTrip(trip);
        trip.getItems().forEach(item -> item.setPacked(!List.of(forgotten).contains(item.getName())));
    }

    private void addExample(Trip trip, int packed) {
        createTrip(trip);
        trip.getItems().stream().limit(packed).forEach(item -> item.setPacked(true));
    }

    @Override
    public List<String> getCategories() {
        return rules.getCategories();
    }

    @Override
    public List<Trip> getTrips() {
        return trips;
    }

    @Override
    public void createTrip(Trip trip) {
        // Los elementos salen en el orden de las categorías, aunque sus reglas se hayan añadido después.
        for (String category : rules.getCategories()) {
            for (ItemRule rule : rules.getRules()) {
                if (rule.category().equals(category) && rule.appliesTo(trip) && !contains(trip, rule)) {
                    trip.getItems().add(rule.createItem(trip));
                }
            }
        }
        trips.addFirst(trip);
    }

    @Override
    public void createTrip(Trip trip, Template template) {
        template.items().forEach(item -> trip.getItems().add(item.copyUnpacked()));
        trips.addFirst(trip);
    }

    /** Si dos reglas ponen lo mismo en un viaje, solo cuenta la primera. */
    private static boolean contains(Trip trip, ItemRule rule) {
        return trip.getItemsOf(rule.category()).stream().anyMatch(item -> item.getName().equals(rule.name()));
    }

    @Override
    public void saveItems(Trip trip) {
        // En memoria no hay nada que guardar.
    }

    @Override
    public List<Template> getTemplates() {
        return templates;
    }

    @Override
    public void saveTemplate(Template template) {
        templates.addFirst(template);
    }

    @Override
    public void deleteTemplate(Template template) {
        templates.remove(template);
    }
}
