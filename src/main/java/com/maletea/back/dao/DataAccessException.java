package com.maletea.back.dao;

/**
 * Error al leer o guardar en la base de datos.
 * Es unchecked para que las interfaces de servicio no tengan que declarar SQLException.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
