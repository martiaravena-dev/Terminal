package com.example.terminal.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResumenHistorialTest {

    @Test
    void formateaResumenConElFormatoSolicitado() {
        ResumenHistorial resumen = new ResumenHistorial(3, 10, 2, 8);

        assertEquals(
                "Modificaciones = 3 | total de buses = 10 | Buses eliminados = 2 | Buses actualmente registrados = 8",
                resumen.formatear());
    }

    @Test
    void formateaResumenVacio() {
        ResumenHistorial resumen = new ResumenHistorial(0, 0, 0, 0);

        assertEquals(
                "Modificaciones = 0 | total de buses = 0 | Buses eliminados = 0 | Buses actualmente registrados = 0",
                resumen.formatear());
    }
}
