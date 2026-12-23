package com.maletea.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemRuleTest {

    private static final Set<TripType> ANY_TYPE = EnumSet.allOf(TripType.class);
    private static final Set<Season> ANY_SEASON = EnumSet.allOf(Season.class);

    private static Trip trip(int days, int people, TripType type, Season season) {
        return new Trip("Cádiz", LocalDate.of(2027, 7, 3), days, people, type, season);
    }

    private static int quantity(QuantityMode mode, int days, int people) {
        ItemRule rule = new ItemRule("Camisetas", "Ropa", ANY_TYPE, ANY_SEASON, mode, 2);
        return rule.createItem(trip(days, people, TripType.BEACH, Season.SUMMER)).getQuantity();
    }

    @Test
    void calculatesTheQuantityOfEachMode() {
        assertEquals(2, quantity(QuantityMode.PER_TRIP, 5, 3));
        assertEquals(6, quantity(QuantityMode.PER_PERSON, 5, 3));
        assertEquals(30, quantity(QuantityMode.PER_DAY, 5, 3));
    }

    @Test
    void longTripsDoNotNeedMoreThanSevenChanges() {
        assertEquals(14, quantity(QuantityMode.PER_DAY, 7, 1));
        assertEquals(14, quantity(QuantityMode.PER_DAY, 30, 1));
    }

    @Test
    void appliesOnlyWhenTypeAndSeasonMatch() {
        ItemRule rule = new ItemRule("Bañador", "Ropa", Set.of(TripType.BEACH), Set.of(Season.SUMMER),
                QuantityMode.PER_PERSON, 1);
        assertTrue(rule.appliesTo(trip(3, 1, TripType.BEACH, Season.SUMMER)));
        assertFalse(rule.appliesTo(trip(3, 1, TripType.CITY, Season.SUMMER)));
        assertFalse(rule.appliesTo(trip(3, 1, TripType.BEACH, Season.WINTER)));
    }

    @Test
    void summaryExplainsWhenItIsPacked() {
        assertEquals("Todos los viajes. 1 por viaje",
                new ItemRule("Tiritas", "Botiquín", ANY_TYPE, ANY_SEASON, QuantityMode.PER_TRIP, 1).getSummary());
        assertEquals("Playa, verano u otoño. 2 por persona",
                new ItemRule("Bañador", "Ropa", Set.of(TripType.BEACH), Set.of(Season.AUTUMN, Season.SUMMER),
                        QuantityMode.PER_PERSON, 2).getSummary());
    }
}
