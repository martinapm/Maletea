package com.maletea.front.util;

import com.maletea.back.service.DemoTripService;
import com.maletea.back.service.TripService;

/** Datos compartidos por las pantallas mientras la aplicación está abierta. */
public final class Session {

    // Cuando esté la base de datos, se cambia aquí por el servicio real.
    private static final TripService TRIP_SERVICE = new DemoTripService();

    private static String userName;

    private Session() {
    }

    public static TripService trips() {
        return TRIP_SERVICE;
    }

    public static String getUserName() {
        return userName;
    }

    public static void setUserName(String name) {
        userName = name;
    }
}
