package com.example.terminal.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBD {

    // =====================================================================
    // Datos de conexión de Laragon (MySQL/MariaDB).
    // Ajusta la base de datos, el usuario o la clave según tu instalación.
    // =====================================================================
    private static final String URL = "";
    private static final String USUARIO = "";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void main(String[] args) {
        try (Connection con = ConexionBD.getConnection()) {
            System.out.println("Conexión a la base de datos exitosa");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
