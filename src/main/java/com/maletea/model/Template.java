package com.maletea.model;

import java.util.List;

/** Una lista de equipaje guardada para usarla en otros viajes. */
public record Template(String name, TripType type, List<Item> items) {

    /** Copia los elementos, para que los cambios del viaje no afecten a la plantilla ni al revés. */
    public Template {
        items = items.stream().map(Item::copyUnpacked).toList();
    }
}
