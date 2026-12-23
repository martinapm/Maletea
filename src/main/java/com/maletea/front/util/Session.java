package com.maletea.front.util;

import com.maletea.back.service.DemoRuleService;
import com.maletea.back.service.DemoTripService;
import com.maletea.back.service.DemoUserService;
import com.maletea.back.service.RuleService;
import com.maletea.back.service.TripService;
import com.maletea.back.service.UserService;
import com.maletea.model.User;

/** Datos compartidos por las pantallas mientras la aplicación está abierta. */
public final class Session {

    // Cuando esté la base de datos, se cambian aquí por los servicios reales.
    private static final UserService USER_SERVICE = new DemoUserService();
    private static final RuleService RULE_SERVICE = new DemoRuleService();
    private static final TripService TRIP_SERVICE = new DemoTripService(RULE_SERVICE);

    /** Quien ha iniciado sesión, o null si no hay nadie. */
    private static User user;

    private Session() {
    }

    public static UserService users() {
        return USER_SERVICE;
    }

    public static RuleService rules() {
        return RULE_SERVICE;
    }

    public static TripService trips() {
        return TRIP_SERVICE;
    }

    public static User getUser() {
        return user;
    }

    /** Guarda quién ha entrado y abre su primera pantalla, según su rol. */
    public static void start(User newUser) {
        user = newUser;
        if (user.isAdmin()) {
            Navigator.showRules();
        } else {
            Navigator.showTrips();
        }
    }

    public static void close() {
        user = null;
        Navigator.showLogin();
    }
}
