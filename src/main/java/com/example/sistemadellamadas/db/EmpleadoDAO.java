package com.example.sistemadellamadas.db;

import com.example.sistemadellamadas.EmployeeModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {

    public int obtenerCargoId(String nombreCargo) throws SQLException {
        String sql = "SELECT CargoID FROM Cargo WHERE NombreCargo = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nombreCargo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) return rs.getInt("CargoID");
            return -1;
        }
    }

    public boolean registrarNuevoEmpleado(
            String nombres, String apellidos, String direccion, String telefono, String dui, String nombreCargo,
            String username, String contrasena) throws SQLException
    {
        int cargoId = obtenerCargoId(nombreCargo);
        if (cargoId == -1) { return false; }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // --- PASO A: INSERTAR EN LA TABLA EMPLEADO ---
            String sqlEmpleado = "INSERT INTO Empleado (Nombres, Apellidos, Direccion, Telefono, DUI, CargoID_FK) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmtEmpleado = conn.prepareStatement(sqlEmpleado, Statement.RETURN_GENERATED_KEYS);

            pstmtEmpleado.setString(1, nombres);
            pstmtEmpleado.setString(2, apellidos);
            pstmtEmpleado.setString(3, direccion);
            pstmtEmpleado.setString(4, telefono);
            pstmtEmpleado.setString(5, dui);
            pstmtEmpleado.setInt(6, cargoId);

            int filasAfectadas = pstmtEmpleado.executeUpdate();
            if (filasAfectadas == 0) throw new SQLException("Fallo la inserción del Empleado.");

            ResultSet generatedKeys = pstmtEmpleado.getGeneratedKeys();
            if (!generatedKeys.next()) throw new SQLException("Fallo la inserción del Empleado, no se obtuvo el ID.");
            int empleadoId = generatedKeys.getInt(1);

            // --- PASO B: INSERTAR EN LA TABLA USUARIO ---
            String sqlUsuario = "INSERT INTO Usuario (NombreUsuario, Contrasena, Rol, EmpleadoID_FK) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmtUsuario = conn.prepareStatement(sqlUsuario);

            pstmtUsuario.setString(1, username);
            pstmtUsuario.setString(2, contrasena);
            pstmtUsuario.setString(3, nombreCargo);
            pstmtUsuario.setInt(4, empleadoId);

            pstmtUsuario.executeUpdate();

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Error de Transacción (Registro Nuevo Empleado). Rollback ejecutado.");
            if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { System.err.println("Error al hacer rollback: " + ex.getMessage()); } }
            throw e;
        } finally {
            if (conn != null) { try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { System.err.println("Error al cerrar conexión: " + e.getMessage()); } }
        }
    }


    public List<EmployeeModel> getAllEmpleados() {
        List<EmployeeModel> empleados = new ArrayList<>();
        String sql = "SELECT e.EmpleadoID, e.Nombres, e.Apellidos, e.DUI, e.Telefono, e.Direccion, c.CargoID, c.NombreCargo, u.UsuarioID, u.NombreUsuario, u.Contrasena FROM Empleado e JOIN Cargo c ON e.CargoID_FK = c.CargoID JOIN Usuario u ON u.EmpleadoID_FK = e.EmpleadoID ORDER BY e.Nombres";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                EmployeeModel empleado = new EmployeeModel(
                        rs.getInt("EmpleadoID"),
                        rs.getString("Nombres"),
                        rs.getString("Apellidos"),
                        rs.getString("DUI"),
                        rs.getString("Telefono"),
                        rs.getString("Direccion"),
                        rs.getInt("CargoID"),
                        rs.getString("NombreCargo"),
                        rs.getInt("UsuarioID"),
                        rs.getString("NombreUsuario"),
                        rs.getString("Contrasena")
                );
                empleados.add(empleado);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todos los empleados: " + e.getMessage());
        }
        return empleados;
    }

    public boolean updateEmpleado(EmployeeModel empleado) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Update Usuario
            String sqlUserUpdate = "UPDATE Usuario SET NombreUsuario=?, Contrasena=? WHERE UsuarioID=?";
            try (PreparedStatement pstmtUser = conn.prepareStatement(sqlUserUpdate)) {
                pstmtUser.setString(1, empleado.getUsername());
                pstmtUser.setString(2, empleado.getContrasena());
                pstmtUser.setInt(3, empleado.getUsuarioID());
                pstmtUser.executeUpdate();
            }

            // 2. Update Empleado
            String sqlEmpUpdate = "UPDATE Empleado SET Nombres=?, Apellidos=?, Direccion=?, Telefono=?, DUI=?, CargoID_FK=? WHERE EmpleadoID=?";
            try (PreparedStatement pstmtEmp = conn.prepareStatement(sqlEmpUpdate)) {
                pstmtEmp.setString(1, empleado.getNombres());
                pstmtEmp.setString(2, empleado.getApellidos());
                pstmtEmp.setString(3, empleado.getDireccion());
                pstmtEmp.setString(4, empleado.getTelefono());
                pstmtEmp.setString(5, empleado.getDui());
                pstmtEmp.setInt(6, empleado.getCargoID());
                pstmtEmp.setInt(7, empleado.getEmpleadoID());
                pstmtEmp.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al actualizar empleado (TRANSACCIÓN REVERTIDA): " + e.getMessage());
            if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { System.err.println("Error al hacer rollback: " + ex.getMessage()); } }
            return false;
        } finally {
            if (conn != null) { try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { System.err.println("Error al cerrar conexión: " + e.getMessage()); } }
        }
    }

    // --- D - ELIMINAR (DELETE) ---
    public boolean deleteEmpleado(int empleadoId, int usuarioId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Eliminar de la tabla Usuario (Debe ir primero)
            String sqlUserDel = "DELETE FROM Usuario WHERE UsuarioID = ?";
            try (PreparedStatement pstmtUser = conn.prepareStatement(sqlUserDel)) {
                pstmtUser.setInt(1, usuarioId);
                pstmtUser.executeUpdate();
            }

            // 2. Eliminar de la tabla Empleado
            String sqlEmpDel = "DELETE FROM Empleado WHERE EmpleadoID = ?";
            try (PreparedStatement pstmtEmp = conn.prepareStatement(sqlEmpDel)) {
                pstmtEmp.setInt(1, empleadoId);
                pstmtEmp.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Error al eliminar empleado (TRANSACCIÓN REVERTIDA): " + e.getMessage());
            if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { System.err.println("Error al hacer rollback: " + ex.getMessage()); } }
            return false;
        } finally {
            if (conn != null) { try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { System.err.println("Error al cerrar conexión: " + e.getMessage()); } }
        }
    }
}