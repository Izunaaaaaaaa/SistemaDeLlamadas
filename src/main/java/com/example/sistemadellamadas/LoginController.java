package com.example.sistemadellamadas;

import com.example.sistemadellamadas.db.DatabaseConnection;
import com.example.sistemadellamadas.db.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;

    @FXML
    protected void onLoginButtonClick() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (authenticate(username, password)) {
            // El diálogo se muestra antes de cargar el menú
            showAlert(Alert.AlertType.INFORMATION, "Login Exitoso", "Bienvenido " + SessionManager.getCurrentUserName());
            loadMainMenu();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error de Login", "Usuario o contraseña incorrectos.");
        }
    }

    private boolean authenticate(String username, String password) {
        String sql = "SELECT u.EmpleadoID_FK, e.Nombres, e.Apellidos, c.NombreCargo " +
                "FROM Usuario u JOIN Empleado e ON u.EmpleadoID_FK = e.EmpleadoID " +
                "JOIN Cargo c ON e.CargoID_FK = c.CargoID " +
                "WHERE u.NombreUsuario = ? AND u.Contrasena = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int empleadoId = rs.getInt("EmpleadoID_FK");
                String nombres = rs.getString("Nombres");
                String apellidos = rs.getString("Apellidos");
                String cargo = rs.getString("NombreCargo");

                String nombreCompleto = nombres + " " + apellidos;

                SessionManager.login(empleadoId, nombreCompleto, cargo);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error de autenticación (SQL): " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo conectar o autenticar. Detalle: " + e.getMessage());
        }
        return false;
    }

    private void loadMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/sistemadellamadas/main-menu-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root);

            // --- FIX CLAVE: Ruta a /styles.css (raíz de resources) ---
            String cssPath = getClass().getResource("/styles.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
            // --------------------------------------------------------

            stage.setScene(scene);
            stage.setFullScreen(true);
        } catch (IOException e) {
            System.err.println("Error al cargar el Menú Principal: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error de Aplicación", "No se pudo cargar la pantalla principal.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage ownerStage = (Stage) loginButton.getScene().getWindow();
        alert.initOwner(ownerStage);

        alert.showAndWait();
    }
}