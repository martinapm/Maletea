package com.maletea.back.service;

import com.maletea.model.Template;
import com.maletea.model.Trip;

import java.util.List;

/** Lo que las pantallas necesitan de la lógica y la base de datos. */
public interface TripService {

    /** Categorías disponibles, en el orden en que se muestran. */
    List<String> getCategories();

    /** Todos los viajes, pasados y futuros, en cualquier orden. */
    List<Trip> getTrips();

    /** Rellena la lista de equipaje del viaje según sus datos y lo guarda. */
    void createTrip(Trip trip);

    /** Guarda el viaje con los elementos de la plantilla en lugar de aplicar las reglas. */
    void createTrip(Trip trip, Template template);

    /** Guarda los cambios de la lista: elementos marcados, añadidos, editados o quitados. */
    void saveItems(Trip trip);

    List<Template> getTemplates();

    void saveTemplate(Template template);

    void deleteTemplate(Template template);
}
