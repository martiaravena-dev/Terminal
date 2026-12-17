package com.example.terminal.model;


public enum TipoMicro {
    MICRO_ORUGA("Micro Oruga"),
    MICRO_CORTA("Micro corta"),
    MICRO_ESTANDAR("Micro estandar");

    private final String etiqueta;

    TipoMicro(String etiqueta) {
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
