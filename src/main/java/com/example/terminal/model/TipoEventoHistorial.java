package com.example.terminal.model;

/**
 * Tipos de evento que se guardan en el historial de buses.
 */
public enum TipoEventoHistorial {
    REGISTRO("Registro"),
    MODIFICACION("Modificación"),
    ELIMINACION("Eliminación");

    private final String etiqueta;

    TipoEventoHistorial(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
