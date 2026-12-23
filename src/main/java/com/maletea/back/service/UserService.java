package com.maletea.back.service;

import com.maletea.model.Role;
import com.maletea.model.User;

import java.util.List;
import java.util.Optional;

/** Cuentas de usuario: entrar, registrarse y lo que puede hacer el administrador. */
public interface UserService {

    /**
     * La cuenta, o vacío si el correo o la contraseña no son correctos.
     * También devuelve las desactivadas, para que la pantalla pueda explicar por qué no se entra.
     */
    Optional<User> login(String email, String password);

    /** Crea una cuenta activa. Vacío si ya hay una con ese correo. */
    Optional<User> createUser(String name, String email, String password, Role role);

    List<User> getUsers();

    void changeRole(User user, Role role);

    /** Activa o desactiva la cuenta, sin borrar nada suyo. */
    void setActive(User user, boolean active);

    /** Borra la cuenta con todos sus viajes y plantillas. */
    void deleteUser(User user);
}
