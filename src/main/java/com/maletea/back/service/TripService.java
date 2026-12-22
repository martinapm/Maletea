package com.maletea.back.service;

import com.maletea.model.Trip;

import java.util.List;

/** Lo que las pantallas necesitan de la lógica y la base de datos. */
public interface TripService {

    /** Categorías disponibles, en el orden en que se muestran. */
    List<String> getCategories();

    List<Trip> getTrips();

    /** Rellena la lista de equipaje del viaje según sus datos y lo guarda. */
    void createTrip(Trip trip);

    /** Guarda los cambios de la lista: elementos marcados, añadidos, editados o quitados. */
    void saveItems(Trip trip);
}
