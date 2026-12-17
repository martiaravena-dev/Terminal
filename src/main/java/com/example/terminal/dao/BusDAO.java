package com.example.terminal.dao;

import com.example.terminal.conexion.ConexionBD;
import com.example.terminal.model.Bus;
import com.example.terminal.model.EventoHistorial;
import com.example.terminal.model.ResumenHistorial;
import com.example.terminal.model.TipoEventoHistorial;
import com.example.terminal.model.TipoMicro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/**
 * Única clase de acceso a datos: CRUD de buses, historial y resumen.
 * Cada operación de escritura y su evento de historial se confirman en
 * una misma transacción.
 */
public class BusDAO {

    private static final int ERROR_PATENTE_DUPLICADA = 1062;

    private static final String COLUMNAS_BUS =
            "patente, conductor, edad_conductor, tipo_micro, electrico";

    private static final String SQL_INSERTAR_BUS = """
            INSERT INTO buses (patente, conductor, edad_conductor, tipo_micro, electrico)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String SQL_SELECCIONAR_BUSES =
            "SELECT " + COLUMNAS_BUS + " FROM buses";

    private static final String SQL_ACTUALIZAR_BUS = """
            UPDATE buses
            SET patente = ?, conductor = ?, edad_conductor = ?, tipo_micro = ?, electrico = ?
            WHERE patente = ?
            """;

    private static final String SQL_ELIMINAR_BUS =
            "DELETE FROM buses WHERE patente = ?";

    private static final String SQL_INSERTAR_EVENTO = """
            INSERT INTO historial_buses
                (tipo_evento, patente, conductor, edad_conductor, tipo_micro, electrico)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_LISTAR_HISTORIAL = """
            SELECT id, fecha_evento, tipo_evento, patente, conductor,
                   edad_conductor, tipo_micro, electrico
            FROM historial_buses
            ORDER BY id DESC
            """;

    private static final String SQL_RESUMEN = """
            SELECT
                COALESCE(SUM(CASE WHEN tipo_evento = 'MODIFICACION' THEN 1 ELSE 0 END), 0) AS modificaciones,
                COALESCE(SUM(CASE WHEN tipo_evento = 'REGISTRO' THEN 1 ELSE 0 END), 0) AS total_buses,
                COALESCE(SUM(CASE WHEN tipo_evento = 'ELIMINACION' THEN 1 ELSE 0 END), 0) AS eliminados,
                (SELECT COUNT(*) FROM buses) AS registrados
            FROM historial_buses
            """;

    public Bus registrar(String patente, String conductor, int edadConductor,
                         TipoMicro tipoMicro, boolean electrico) {
        Bus bus = new Bus(patente, conductor, edadConductor, tipoMicro, electrico);
        try (Connection conexion = ConexionBD.getConnection()) {
            try {
                conexion.setAutoCommit(false);
                try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_BUS)) {
                    llenarParametrosBus(sentencia, bus);
                    sentencia.executeUpdate();
                }
                insertarEvento(conexion, TipoEventoHistorial.REGISTRO, bus);
                conexion.commit();
                return bus;
            } catch (SQLException e) {
                revertir(conexion);
                throw errorDeEscritura(e,
                        "No se pudo registrar el bus " + bus.patente() + ".", bus.patente());
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar para registrar el bus " + bus.patente() + ".", e);
        }
    }

    public Bus actualizar(String patenteOriginal, String patente, String conductor,
                          int edadConductor, TipoMicro tipoMicro, boolean electrico) {
        if (patenteOriginal == null || patenteOriginal.isBlank()) {
            throw new IllegalArgumentException("Debes indicar el bus que quieres actualizar.");
        }
        String claveOriginal = patenteOriginal.trim().toUpperCase();
        Bus actualizado = new Bus(patente, conductor, edadConductor, tipoMicro, electrico);
        try (Connection conexion = ConexionBD.getConnection()) {
            try {
                conexion.setAutoCommit(false);
                Bus original = buscarPorPatente(conexion, claveOriginal);
                if (original == null) {
                    throw new IllegalArgumentException(
                            "No existe un bus registrado con la patente " + claveOriginal + ".");
                }
                try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_BUS)) {
                    llenarParametrosBus(sentencia, actualizado);
                    sentencia.setString(6, claveOriginal);
                    sentencia.executeUpdate();
                }
                if (!original.equals(actualizado)) {
                    insertarEvento(conexion, TipoEventoHistorial.MODIFICACION, actualizado);
                }
                conexion.commit();
                return actualizado;
            } catch (IllegalArgumentException e) {
                revertir(conexion);
                throw e;
            } catch (SQLException e) {
                revertir(conexion);
                throw errorDeEscritura(e,
                        "No se pudo actualizar el bus " + claveOriginal + ".", actualizado.patente());
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar para actualizar el bus " + claveOriginal + ".", e);
        }
    }

    public List<Bus> buscar(String textoPatente, TipoMicro tipoMicro) {
        boolean filtrarPatente = textoPatente != null && !textoPatente.isBlank();
        StringBuilder sql = new StringBuilder(SQL_SELECCIONAR_BUSES).append(" WHERE 1 = 1");
        if (filtrarPatente) {
            sql.append(" AND patente LIKE ? ESCAPE '!'");
        }
        if (tipoMicro != null) {
            sql.append(" AND tipo_micro = ?");
        }
        sql.append(" ORDER BY id");

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            int indice = 1;
            if (filtrarPatente) {
                String filtro = textoPatente.trim().toUpperCase();
                sentencia.setString(indice++, "%" + escaparLike(filtro) + "%");
            }
            if (tipoMicro != null) {
                sentencia.setString(indice, tipoMicro.name());
            }
            try (ResultSet filas = sentencia.executeQuery()) {
                List<Bus> buses = new ArrayList<>();
                while (filas.next()) {
                    buses.add(mapearBus(filas));
                }
                return List.copyOf(buses);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar la tabla de buses.", e);
        }
    }

    public boolean eliminar(String patente) {
        if (patente == null || patente.isBlank()) {
            return false;
        }
        String clave = patente.trim().toUpperCase();
        try (Connection conexion = ConexionBD.getConnection()) {
            try {
                conexion.setAutoCommit(false);
                Bus bus = buscarPorPatente(conexion, clave);
                if (bus == null) {
                    conexion.rollback();
                    return false;
                }
                try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR_BUS)) {
                    sentencia.setString(1, clave);
                    sentencia.executeUpdate();
                }
                insertarEvento(conexion, TipoEventoHistorial.ELIMINACION, bus);
                conexion.commit();
                return true;
            } catch (SQLException e) {
                revertir(conexion);
                throw new PersistenciaException(
                        "No se pudo eliminar el bus " + clave + ".", e);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar para eliminar el bus " + clave + ".", e);
        }
    }

    /**
     * @return todos los eventos, del más reciente al más antiguo.
     */
    public List<EventoHistorial> listarHistorial() {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_HISTORIAL);
             ResultSet filas = sentencia.executeQuery()) {
            List<EventoHistorial> eventos = new ArrayList<>();
            while (filas.next()) {
                eventos.add(mapearEvento(filas));
            }
            return List.copyOf(eventos);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el historial de buses.", e);
        }
    }

    public ResumenHistorial obtenerResumen() {
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_RESUMEN);
             ResultSet fila = sentencia.executeQuery()) {
            if (!fila.next()) {
                return new ResumenHistorial(0, 0, 0, 0);
            }
            return new ResumenHistorial(
                    fila.getLong("modificaciones"),
                    fila.getLong("total_buses"),
                    fila.getLong("eliminados"),
                    fila.getLong("registrados"));
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo calcular el resumen del historial.", e);
        }
    }

    /**
     * Inserta un evento usando la conexión y transacción de la operación
     * principal. No abre ni cierra la conexión.
     */
    private static void insertarEvento(Connection conexion, TipoEventoHistorial tipo, Bus bus)
            throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_EVENTO)) {
            sentencia.setString(1, tipo.name());
            sentencia.setString(2, bus.patente());
            sentencia.setString(3, bus.conductor());
            sentencia.setInt(4, bus.edadConductor());
            sentencia.setString(5, bus.tipoMicro().name());
            sentencia.setBoolean(6, bus.electrico());
            sentencia.executeUpdate();
        }
    }

    private static Bus buscarPorPatente(Connection conexion, String patente) throws SQLException {
        String sql = SQL_SELECCIONAR_BUSES + " WHERE patente = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, patente);
            try (ResultSet fila = sentencia.executeQuery()) {
                return fila.next() ? mapearBus(fila) : null;
            }
        }
    }

    private static void llenarParametrosBus(PreparedStatement sentencia, Bus bus) throws SQLException {
        sentencia.setString(1, bus.patente());
        sentencia.setString(2, bus.conductor());
        sentencia.setInt(3, bus.edadConductor());
        sentencia.setString(4, bus.tipoMicro().name());
        sentencia.setBoolean(5, bus.electrico());
    }

    private static Bus mapearBus(ResultSet fila) throws SQLException {
        String patente = fila.getString("patente");
        try {
            return new Bus(
                    patente,
                    fila.getString("conductor"),
                    fila.getInt("edad_conductor"),
                    TipoMicro.valueOf(fila.getString("tipo_micro")),
                    fila.getBoolean("electrico"));
        } catch (IllegalArgumentException e) {
            throw new SQLException("Datos inválidos en la fila del bus " + patente + ".", e);
        }
    }

    private static EventoHistorial mapearEvento(ResultSet fila) throws SQLException {
        String patente = fila.getString("patente");
        try {
            return new EventoHistorial(
                    fila.getLong("id"),
                    fila.getTimestamp("fecha_evento").toLocalDateTime(),
                    TipoEventoHistorial.valueOf(fila.getString("tipo_evento")),
                    patente,
                    fila.getString("conductor"),
                    fila.getInt("edad_conductor"),
                    TipoMicro.valueOf(fila.getString("tipo_micro")),
                    fila.getBoolean("electrico"));
        } catch (IllegalArgumentException e) {
            throw new SQLException("Datos inválidos en el historial del bus " + patente + ".", e);
        }
    }

    /**
     * Traduce el error de MySQL a una excepción entendible por el
     * controlador: patente duplicada o fallo de persistencia.
     */
    private static RuntimeException errorDeEscritura(SQLException e, String mensaje, String patente) {
        if (e instanceof SQLIntegrityConstraintViolationException
                && e.getErrorCode() == ERROR_PATENTE_DUPLICADA) {
            return new IllegalArgumentException(
                    "Ya existe un bus registrado con la patente " + patente + ".", e);
        }
        return new PersistenciaException(mensaje, e);
    }

    /**
     * Escapa los comodines de LIKE para que el filtro se comporte como una
     * búsqueda literal.
     */
    private static String escaparLike(String valor) {
        return valor.replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }

    private static void revertir(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException ignored) {
            // Si el rollback falla, la conexión se cierra de todos modos.
        }
    }
}
