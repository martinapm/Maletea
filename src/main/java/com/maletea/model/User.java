package com.maletea.model;

/**
 * Una cuenta. El correo la identifica. La contraseña no sale nunca de la parte de datos.
 * Con una cuenta desactivada no se puede entrar, pero conserva sus viajes.
 */
public record User(String name, String email, Role role, boolean active) {

    /** Las cuentas nuevas empiezan activas. */
    public User(String name, String email, Role role) {
        this(name, email, role, true);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
