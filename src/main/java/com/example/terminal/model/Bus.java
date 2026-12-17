package com.example.terminal.model;

import java.util.regex.Pattern;

/**
 * Bus registrado. Es inmutable: se valida al momento de construirse.
 */
public record Bus(String patente, String conductor, int edadConductor, TipoMicro tipoMicro, boolean electrico) {

    private static final Pattern PATENTE_VALIDA = Pattern.compile("^[A-Z0-9]{5,8}$");
    private static final int LARGO_MAXIMO_CONDUCTOR = 80;
    private static final int EDAD_MINIMA_CONDUCTOR = 18;
    private static final int EDAD_MAXIMA_CONDUCTOR = 75;

    public Bus {
        patente = normalizarPatente(patente);
        conductor = validarConductor(conductor);
        validarEdad(edadConductor);
        if (tipoMicro == null) {
            throw new IllegalArgumentException("Debes seleccionar el tipo de micro.");
        }
    }

    private static String normalizarPatente(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("La patente es obligatoria.");
        }
        String patente = valor.trim().toUpperCase();
        if (!PATENTE_VALIDA.matcher(patente).matches()) {
            throw new IllegalArgumentException(
                    "La patente debe tener entre 5 y 8 caracteres alfanuméricos (ej: ABCD12).");
        }
        return patente;
    }

    private static String validarConductor(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El conductor es obligatorio.");
        }
        String conductor = valor.trim();
        if (conductor.length() > LARGO_MAXIMO_CONDUCTOR) {
            throw new IllegalArgumentException(
                    "El nombre del conductor no puede superar " + LARGO_MAXIMO_CONDUCTOR + " caracteres.");
        }
        return conductor;
    }

    private static void validarEdad(int edad) {
        if (edad < EDAD_MINIMA_CONDUCTOR || edad > EDAD_MAXIMA_CONDUCTOR) {
            throw new IllegalArgumentException(
                    "La edad del conductor debe estar entre " + EDAD_MINIMA_CONDUCTOR
                            + " y " + EDAD_MAXIMA_CONDUCTOR + " años.");
        }
    }
}
