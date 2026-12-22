package com.maletea.back.service;

import com.maletea.model.Item;
import com.maletea.model.Season;
import com.maletea.model.Template;
import com.maletea.model.Trip;
import com.maletea.model.TripType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DATOS DE EJEMPLO en memoria, para poder trabajar en las pantallas sin base de datos.
 * Las cantidades son inventadas: las sustituirán las reglas reales del grupo.
 */
public class DemoTripService implements TripService {

    private static final String CLOTHES = "Ropa";
    private static final String TOILETRIES = "Aseo";
    private static final String DOCUMENTS = "Documentación";
    private static final String ELECTRONICS = "Electrónica";
    private static final String FIRST_AID = "Botiquín";

    private final List<Trip> trips = new ArrayList<>();
    private final List<Template> templates = new ArrayList<>();

    public DemoTripService() {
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
        return List.of(CLOTHES, TOILETRIES, DOCUMENTS, ELECTRONICS, FIRST_AID);
    }

    @Override
    public List<Trip> getTrips() {
        return trips;
    }

    @Override
    public void createTrip(Trip trip) {
        int people = trip.getPeople();
        int changes = Math.min(trip.getDays(), 7) * people;

        add(trip, "Camisetas", CLOTHES, changes);
        add(trip, "Ropa interior", CLOTHES, changes);
        add(trip, "Calcetines", CLOTHES, changes);
        add(trip, "Pantalones", CLOTHES, Math.clamp(trip.getDays() / 3, 1, 3) * people);
        switch (trip.getType()) {
            case BEACH -> {
                add(trip, "Bañador", CLOTHES, 2 * people);
                add(trip, "Chanclas", CLOTHES, people);
                add(trip, "Toalla de playa", CLOTHES, people);
            }
            case CITY -> add(trip, "Calzado cómodo", CLOTHES, people);
            case MOUNTAIN -> {
                add(trip, "Botas de montaña", CLOTHES, people);
                add(trip, "Chubasquero", CLOTHES, people);
            }
        }
        if (trip.getSeason() == Season.WINTER) {
            add(trip, "Abrigo", CLOTHES, people);
            add(trip, "Gorro y guantes", CLOTHES, people);
        }
        add(trip, "Cepillo de dientes", TOILETRIES, people);
        add(trip, "Pasta de dientes", TOILETRIES, 1);
        add(trip, "Desodorante", TOILETRIES, people);
        if (trip.getType() == TripType.BEACH || trip.getSeason() == Season.SUMMER) {
            add(trip, "Protector solar", TOILETRIES, 1);
        }
        add(trip, "DNI o pasaporte", DOCUMENTS, people);
        add(trip, "Tarjeta sanitaria", DOCUMENTS, people);
        add(trip, "Billetes y reservas", DOCUMENTS, 1);
        add(trip, "Cargador del móvil", ELECTRONICS, people);
        add(trip, "Batería externa", ELECTRONICS, 1);
        add(trip, "Medicación habitual", FIRST_AID, people);
        add(trip, "Tiritas", FIRST_AID, 1);

        trips.addFirst(trip);
    }

    @Override
    public void createTrip(Trip trip, Template template) {
        template.items().forEach(item -> trip.getItems().add(item.copyUnpacked()));
        trips.addFirst(trip);
    }

    private void add(Trip trip, String name, String category, int quantity) {
        trip.getItems().add(new Item(name, category, quantity));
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
