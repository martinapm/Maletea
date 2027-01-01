package com.maletea.back.dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * La base de datos SQLite de la aplicación: dónde está, cómo se abre y cómo se crea la primera vez.
 *
 * <p>Cada DAO pide una conexión con {@link #getConnection()} y la cierra al terminar
 * (try-with-resources). SQLite es un archivo local, así que abrir conexiones es barato
 * y no hace falta un pool.
 */
public class Database {

    /** Versión del esquema que entiende este código. Tiene que coincidir con el user_version de schema.sql. */
    static final int SCHEMA_VERSION = 1;

    private static final String SCHEMA = "/com/maletea/back/db/schema.sql";
    private static final String DATA = "/com/maletea/back/db/data.sql";

    private final String url;

    /** Base de datos en el archivo indicado. La carpeta se crea si no existe. */
    public Database(Path file) {
        try {
            Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
        } catch (IOException e) {
            throw new DataAccessException("No se puede crear la carpeta de la base de datos: " + file, e);
        }
        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
    }

    /** La base de datos de siempre: maletea.db en la carpeta .maletea del usuario. */
    public static Database openDefault() {
        return new Database(Path.of(System.getProperty("user.home"), ".maletea", "maletea.db"));
    }

    /**
     * Una conexión nueva con las claves ajenas activadas.
     * SQLite las trae desactivadas y el ajuste es por conexión: sin esto no funcionan los ON DELETE.
     */
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
        return connection;
    }

    /**
     * Deja la base de datos lista para usarse. Se llama una vez al arrancar la aplicación.
     * Si está vacía, crea las tablas y carga los datos iniciales, todo en una transacción:
     * si algo falla no queda a medias y se vuelve a intentar en el siguiente arranque.
     */
    public void initialize() {
        try (Connection connection = getConnection()) {
            int version = getVersion(connection);
            if (version == SCHEMA_VERSION) {
                return;
            }
            if (version != 0) {
                throw new DataAccessException("La base de datos tiene la versión " + version
                        + " y esta aplicación solo conoce la " + SCHEMA_VERSION + ".");
            }
            connection.setAutoCommit(false);
            try {
                run(connection, SqlScript.load(SCHEMA));
                run(connection, SqlScript.load(DATA));
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("No se puede preparar la base de datos.", e);
        }
    }

    static int getVersion(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA user_version")) {
            return result.getInt(1);
        }
    }

    private static void run(Connection connection, List<String> statements) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        }
    }
}
