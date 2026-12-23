package com.maletea.back.service;

import com.maletea.model.Role;
import com.maletea.model.User;

import java.util.List;
import java.util.Optional;

/** Cuentas de usuario: entrar, registrarse y lo que puede hacer el administrador. */
public interface UserService {

    /** La cuenta, o vacío si el correo o la contraseña no son correctos. */
    Optional<User> login(String email, String password);

    /** Crea una cuenta con el rol de usuario. Vacío si ya hay una con ese correo. */
    Optional<User> register(String name, String email, String password);

    List<User> getUsers();

    void changeRole(User user, Role role);

    /** Borra la cuenta con todos sus viajes y plantillas. */
    void deleteUser(User user);
}
