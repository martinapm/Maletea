package com.maletea.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/** Un elemento de la lista de equipaje. */
public class Item {

    private String name;
    private final String category;
    /** Propiedad JavaFX para que la cantidad se actualice sola en pantalla. */
    private final IntegerProperty quantity;
    private boolean packed;

    public Item(String name, String category, int quantity) {
        this.name = name;
        this.category = category;
        this.quantity = new SimpleIntegerProperty(quantity);
    }

    /** El mismo elemento sin marcar, para plantillas y viajes nuevos. */
    public Item copyUnpacked() {
        return new Item(name, category, getQuantity());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity.get();
    }

    public void setQuantity(int value) {
        quantity.set(value);
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public boolean isPacked() {
        return packed;
    }

    public void setPacked(boolean packed) {
        this.packed = packed;
    }
}
