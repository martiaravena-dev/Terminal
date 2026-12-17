package com.example.terminal.dao;

/**
 * Error de acceso a la base de datos. Evita que las {@code SQLException}
 * de bajo nivel lleguen al controlador o a la vista.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
