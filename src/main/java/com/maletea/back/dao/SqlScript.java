package com.maletea.back.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Lee un archivo .sql y lo parte en sentencias, porque JDBC ejecuta una sentencia cada vez.
 * Quita los comentarios de línea (--) y corta en cada ';' que no esté dentro de unas comillas.
 */
final class SqlScript {

    private SqlScript() {
    }

    /** Sentencias de un recurso del classpath, relativo a esta clase o absoluto (con "/"). */
    static List<String> load(String resource) {
        try (InputStream in = SqlScript.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new DataAccessException("No se encuentra el script " + resource);
            }
            return split(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new DataAccessException("No se puede leer el script " + resource, e);
        }
    }

    static List<String> split(String sql) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (inQuotes) {
                current.append(c);
                // Dentro de un texto, '' es una comilla escapada: se cierra y se vuelve a abrir, así que funciona solo.
                if (c == '\'') {
                    inQuotes = false;
                }
            } else if (c == '\'') {
                current.append(c);
                inQuotes = true;
            } else if (c == '-' && i + 1 < sql.length() && sql.charAt(i + 1) == '-') {
                // Comentario: se salta hasta el final de la línea.
                while (i < sql.length() && sql.charAt(i) != '\n') {
                    i++;
                }
                current.append('\n');
            } else if (c == ';') {
                addIfNotBlank(statements, current);
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        addIfNotBlank(statements, current);
        return statements;
    }

    private static void addIfNotBlank(List<String> statements, StringBuilder statement) {
        String text = statement.toString().strip();
        if (!text.isEmpty()) {
            statements.add(text);
        }
    }
}
