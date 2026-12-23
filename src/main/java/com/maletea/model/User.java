package com.maletea.model;

/** Una cuenta. El correo la identifica. La contraseña no sale nunca de la parte de datos. */
public record User(String name, String email, Role role) {

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
