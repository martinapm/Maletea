package com.maletea.back.service;

import com.maletea.model.Role;
import com.maletea.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CUENTAS DE EJEMPLO en memoria, para poder trabajar en las pantallas sin base de datos.
 * No comprueba la contraseña: entra cualquier correo, y si no tiene cuenta se crea una de usuario.
 * Con admin@maletea.es se entra como administrador.
 */
public class DemoUserService implements UserService {

    private final List<User> users = new ArrayList<>(List.of(
            new User("Admin", "admin@maletea.es", Role.ADMIN),
            new User("Lucía", "lucia@correo.es", Role.USER),
            new User("Marcos", "marcos@correo.es", Role.USER)));

    @Override
    public Optional<User> login(String email, String password) {
        return find(email).or(() -> createUser(email.substring(0, email.indexOf('@')), email, password, Role.USER));
    }

    @Override
    public Optional<User> createUser(String name, String email, String password, Role role) {
        if (find(email).isPresent()) {
            return Optional.empty();
        }
        User user = new User(name, email, role);
        users.add(user);
        return Optional.of(user);
    }

    private Optional<User> find(String email) {
        return users.stream().filter(user -> user.email().equalsIgnoreCase(email)).findFirst();
    }

    @Override
    public List<User> getUsers() {
        return users;
    }

    @Override
    public void changeRole(User user, Role role) {
        users.set(users.indexOf(user), new User(user.name(), user.email(), role, user.active()));
    }

    @Override
    public void setActive(User user, boolean active) {
        users.set(users.indexOf(user), new User(user.name(), user.email(), user.role(), active));
    }

    @Override
    public void deleteUser(User user) {
        users.remove(user);
    }
}
