package com.eventgo.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Único lugar del proyecto donde viven los parámetros de conexión
public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/eventgo";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    // Cierra la conexión sin lanzar error si ya estaba cerrada o es nula
    public static void cerrar(Connection cn) {
        if (cn == null) {
            return;
        }
        try {
            cn.close();
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }

    // Deshace los cambios de una transacción que falló
    public static void revertir(Connection cn) {
        if (cn == null) {
            return;
        }
        try {
            cn.rollback();
        } catch (SQLException e) {
            System.err.println("No se pudo revertir la transacción: " + e.getMessage());
        }
    }
}
