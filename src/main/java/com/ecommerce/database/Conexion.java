package com.ecommerce.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/ecommerce_db";

    private static final String USER =
            "postgres";

    private static final String PASSWORD =
            "12345";

    private static Conexion instance;
    private Connection connection;

    private Conexion() {
        try {
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexión a la base de datos establecida exitosamente");
        } catch (SQLException e) {
            System.err.println("Error al establecer conexión con la base de datos:");
            e.printStackTrace();
        }
    }

    public static synchronized Conexion getInstance() {
        if (instance == null) {
            instance = new Conexion();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
            return connection;
        } catch (SQLException e) {
            System.err.println("Error al obtener conexión:");
            e.printStackTrace();
            return null;
        }
    }

    public void cerrarConexion() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexión cerrada");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión:");
            e.printStackTrace();
        }
    }
}