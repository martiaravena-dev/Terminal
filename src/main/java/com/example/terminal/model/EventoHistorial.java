package com.example.terminal.model;

import java.time.LocalDateTime;

/**
 * Evento del historial: guarda una copia de los datos del bus en el momento
 * en que fue registrado, modificado o eliminado.
 */
public record EventoHistorial(
        long id,
        LocalDateTime fecha,
        TipoEventoHistorial tipo,
        String patente,
        String conductor,
        int edadConductor,
        TipoMicro tipoMicro,
        boolean electrico) {
}
