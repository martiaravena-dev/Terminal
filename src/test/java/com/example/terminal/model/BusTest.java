package com.example.terminal.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BusTest {

    @Test
    void normalizaPatenteYConductor() {
        Bus bus = new Bus(" abcd12 ", "  Juan Pérez  ", 40, TipoMicro.MICRO_CORTA, true);

        assertEquals("ABCD12", bus.patente());
        assertEquals("Juan Pérez", bus.conductor());
        assertEquals(40, bus.edadConductor());
        assertEquals(TipoMicro.MICRO_CORTA, bus.tipoMicro());
        assertTrue(bus.electrico());
    }

    @Test
    void rechazaPatenteInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bus("A B", "Juan Pérez", 40, TipoMicro.MICRO_CORTA, false));
    }

    @Test
    void rechazaConductorVacioOMuyLargo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bus("ABCD12", "   ", 40, TipoMicro.MICRO_CORTA, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Bus("ABCD12", "x".repeat(81), 40, TipoMicro.MICRO_CORTA, false));
    }

    @Test
    void aceptaEdadesEnLosLimitesYRechazaFueraDeRango() {
        assertDoesNotThrow(
                () -> new Bus("AAAA11", "Conductor Joven", 18, TipoMicro.MICRO_CORTA, false));
        assertDoesNotThrow(
                () -> new Bus("BBBB22", "Conductor Mayor", 75, TipoMicro.MICRO_CORTA, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Bus("CCCC33", "Conductor", 17, TipoMicro.MICRO_CORTA, false));
        assertThrows(IllegalArgumentException.class,
                () -> new Bus("DDDD44", "Conductor", 76, TipoMicro.MICRO_CORTA, false));
    }

    @Test
    void rechazaTipoDeMicroNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Bus("ABCD12", "Juan Pérez", 40, null, false));
    }
}
