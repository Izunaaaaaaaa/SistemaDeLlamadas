package com.example.sistemadellamadas.db;

import com.example.sistemadellamadas.CargoModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CargoDAO {

    public int obtenerCargoId(String nombreCargo) throws SQLException {
        String sql = "SELECT CargoID FROM Cargo WHERE NombreCargo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombreCargo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("CargoID");
            }
            return -1;
        }
    }

    public List<CargoModel> getAllCargos() {
        List<CargoModel> cargos = new ArrayList<>();
        String sql = "SELECT CargoID, NombreCargo FROM Cargo ORDER BY NombreCargo";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                CargoModel cargo = new CargoModel(
                        rs.getInt("CargoID"),
                        rs.getString("NombreCargo")
                );
                cargos.add(cargo);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener todos los cargos: " + e.getMessage());
        }
        return cargos;
    }
}