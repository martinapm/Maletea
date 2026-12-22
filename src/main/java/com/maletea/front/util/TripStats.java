package com.maletea.front.util;

import com.maletea.model.Item;
import com.maletea.model.Trip;
import com.maletea.model.TripType;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Cuentas del historial. Todas reciben los viajes ya terminados. */
public final class TripStats {

    private TripStats() {
    }

    public static int totalDays(List<Trip> trips) {
        return trips.stream().mapToInt(Trip::getDays).sum();
    }

    /** Número de viajes de cada tipo, también los que tienen cero. */
    public static Map<String, Long> tripsByType(List<Trip> trips) {
        Map<String, Long> result = new LinkedHashMap<>();
        for (TripType type : TripType.values()) {
            result.put(type.getLabel(), trips.stream().filter(trip -> trip.getType() == type).count());
        }
        return sorted(result, TripType.values().length);
    }

    /** Elementos que más veces se quedaron sin marcar, con el número de viajes en que pasó. */
    public static Map<String, Long> mostForgotten(List<Trip> trips, int limit) {
        Map<String, Long> counts = trips.stream()
                .flatMap(trip -> trip.getItems().stream().filter(item -> !item.isPacked()).map(Item::getName).distinct())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        return sorted(counts, limit);
    }

    /** De mayor a menor y, si empatan, por orden alfabético. */
    private static Map<String, Long> sorted(Map<String, Long> counts, int limit) {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }
}
