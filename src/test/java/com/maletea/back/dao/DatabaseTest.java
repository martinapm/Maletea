package com.maletea.back.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseTest {

    @TempDir
    Path folder;

    private Database database;

    @BeforeEach
    void setUp() {
        // Cada test tiene su propio archivo, dentro de una carpeta que aún no existe.
        database = new Database(folder.resolve("sub").resolve("test.db"));
    }

    private int count(String sql) throws SQLException {
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            return result.getInt(1);
        }
    }

    @Test
    void createsTheFolderAndTheFile() {
        database.initialize();
        assertTrue(Files.exists(folder.resolve("sub").resolve("test.db")));
    }

    @Test
    void createsTheTablesAndLoadsTheInitialData() throws SQLException {
        database.initialize();
        assertEquals(Database.SCHEMA_VERSION, count("PRAGMA user_version"));
        assertEquals(5, count("SELECT count(*) FROM categories"));
        assertEquals(24, count("SELECT count(*) FROM item_rules"));
        assertEquals(0, count("SELECT count(*) FROM users"));
    }

    @Test
    void initializingTwiceDoesNotDuplicateTheData() throws SQLException {
        database.initialize();
        database.initialize();
        assertEquals(5, count("SELECT count(*) FROM categories"));
    }

    @Test
    void everyConnectionEnforcesForeignKeys() throws SQLException {
        database.initialize();
        assertEquals(1, count("PRAGMA foreign_keys"));
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {
            assertThrows(SQLException.class, () -> statement.execute("DELETE FROM categories WHERE id = 1"));
        }
    }

    @Test
    void refusesANewerDatabase() throws SQLException {
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA user_version = 99");
        }
        assertThrows(DataAccessException.class, database::initialize);
    }
}
