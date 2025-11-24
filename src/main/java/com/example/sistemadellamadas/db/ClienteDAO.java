package com.example.sistemadellamadas.db;

import com.example.sistemadellamadas.ClientModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    // --- C - CREAR (INSERT) ---
    public boolean insertClient(ClientModel cliente) {
        String sql = "INSERT INTO Cliente (NombreCompleto, Direccion, Telefono, Email, DUI) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cliente.getNombreCompleto());
            pstmt.setString(2, cliente.getDireccion());
            pstmt.setString(3, cliente.getTelefono());
            pstmt.setString(4, cliente.getEmail());
            pstmt.setString(5, cliente.getDui());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al insertar cliente: " + e.getMessage());
            return false;
        }
    }

    // --- R - LEER (READ/ALL) ---
    public List<ClientModel> getAllClients() {
        List<ClientModel> clientes = new ArrayList<>();
        String sql = "SELECT ClienteID, NombreCompleto, Direccion, Telefono, Email, DUI FROM Cliente ORDER BY NombreCompleto";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                ClientModel cliente = new ClientModel(
                        rs.getInt("ClienteID"),
                        rs.getString("NombreCompleto"),
                        rs.getString("Direccion"),
                        rs.getString("Telefono"),
                        rs.getString("Email"),
                        rs.getString("DUI")
                );
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los clientes: " + e.getMessage());
        }
        return clientes;
    }

    // --- U - ACTUALIZAR (UPDATE) ---
    public boolean updateClient(ClientModel cliente) {
        String sql = "UPDATE Cliente SET NombreCompleto=?, Direccion=?, Telefono=?, Email=?, DUI=? WHERE ClienteID=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, cliente.getNombreCompleto());
            pstmt.setString(2, cliente.getDireccion());
            pstmt.setString(3, cliente.getTelefono());
            pstmt.setString(4, cliente.getEmail());
            pstmt.setString(5, cliente.getDui());
            pstmt.setInt(6, cliente.getClienteID());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar cliente: " + e.getMessage());
            return false;
        }
    }

    // --- D - ELIMINAR (DELETE) ---
    public boolean deleteClient(int clienteId) {
        String sql = "DELETE FROM Cliente WHERE ClienteID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, clienteId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error al eliminar cliente: " + e.getMessage());
            return false;
        }
    }
}