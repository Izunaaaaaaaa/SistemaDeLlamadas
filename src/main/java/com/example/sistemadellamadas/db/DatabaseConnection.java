package com.example.sistemadellamadas.db; // Asegúrate que el paquete sea 'db'

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // --- CONFIGURA TUS DATOS AQUÍ ---
    // El nombre de la base de datos que creaste en Workbench
    private static final String DATABASE_NAME = "sistemadellamadas";

    // El usuario de tu base de datos (por defecto es 'root')
    private static final String DATABASE_USER = "root";

    // La contraseña que pusiste al instalar MySQL
    private static final String DATABASE_PASSWORD = "root";
    // --- ---

    // La URL de conexión (no la cambies)
    private static final String URL = "jdbc:mysql://localhost:3306/" + DATABASE_NAME;

    // El método que usaremos para conectarnos
    public static Connection getConnection() {
        Connection connection = null;
        try {
            // Esto usa el 'driver' que añadimos en el pom.xml
            connection = DriverManager.getConnection(URL, DATABASE_USER, DATABASE_PASSWORD);
            System.out.println("¡Conexión a MySQL exitosa!"); // Mensaje para probar

        } catch (SQLException e) {
            System.err.println("Error al conectar a la base de datos: " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }

    // Un pequeño 'main' solo para probar si la conexión funciona
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            try {
                conn.close(); // Cerramos la conexión si fue exitosa
                System.out.println("Conexión cerrada.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}