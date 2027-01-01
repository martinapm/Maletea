package com.maletea.back.dao;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqlScriptTest {

    @Test
    void splitsOnSemicolons() {
        assertEquals(List.of("SELECT 1", "SELECT 2"), SqlScript.split("SELECT 1;\nSELECT 2;\n"));
    }

    @Test
    void ignoresSemicolonsInComments() {
        String sql = """
                -- Ejecutar PRAGMA foreign_keys = ON; al abrir
                CREATE TABLE a (x INTEGER); -- fin; de verdad
                """;
        assertEquals(List.of("CREATE TABLE a (x INTEGER)"), SqlScript.split(sql));
    }

    @Test
    void keepsSemicolonsAndDashesInsideQuotes() {
        assertEquals(List.of("INSERT INTO a VALUES ('uno; dos -- tres')"),
                SqlScript.split("INSERT INTO a VALUES ('uno; dos -- tres');"));
    }

    @Test
    void handlesEscapedQuotes() {
        assertEquals(List.of("INSERT INTO a VALUES ('l''aigua; fría')", "SELECT 1"),
                SqlScript.split("INSERT INTO a VALUES ('l''aigua; fría'); SELECT 1;"));
    }

    @Test
    void loadsTheProjectScripts() {
        assertFalse(SqlScript.load("/com/maletea/back/db/schema.sql").isEmpty());
        assertFalse(SqlScript.load("/com/maletea/back/db/data.sql").isEmpty());
    }

    @Test
    void failsClearlyWhenTheScriptDoesNotExist() {
        assertThrows(DataAccessException.class, () -> SqlScript.load("/no/existe.sql"));
    }
}
