package com.example.terminal.model;

/**
 * Totales mostrados en la pestaña Historial.
 *
 * @param modificaciones cantidad de modificaciones reales registradas.
 * @param totalBuses     cantidad de buses ingresados desde el inicio.
 * @param eliminados     cantidad de buses eliminados.
 * @param registrados    cantidad de buses que existen actualmente en la tabla.
 */
public record ResumenHistorial(long modificaciones, long totalBuses, long eliminados, long registrados) {

    /**
     * @return el resumen con el formato solicitado por la interfaz.
     */
    public String formatear() {
        return "Modificaciones = " + modificaciones
                + " | total de buses = " + totalBuses
                + " | Buses eliminados = " + eliminados
                + " | Buses actualmente registrados = " + registrados;
    }
}
