package com.example.sistemadellamadas;

import com.example.sistemadellamadas.db.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainMenuController implements Initializable {

    // FXML Buttons
    @FXML private Button registrarAtencionButton;
    @FXML private Button adminClientesButton;
    @FXML private Button adminEmpleadosButton; // Botón a restringir
    @FXML private Button adminServiciosButton;
    @FXML private Button reporteProductividadButton;
    @FXML private Button reporteGeneralButton;
    @FXML private Button reporteClienteButton;

    // El método 'initialize' se ejecuta al cargar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // --- REACTIVACIÓN DE SEGURIDAD ---
        if (!SessionManager.isAdmin()) {
            // Si el usuario NO es Administrador de Sistema, ocultamos el botón
            adminEmpleadosButton.setVisible(false);
            adminEmpleadosButton.setManaged(false); // Oculta y quita el espacio
        }
        // --- FIN DE RESTRICCIÓN ---
    }

    // --- MÉTODOS DE NAVEGACIÓN ---

    @FXML
    private void onRegistrarAtencionClick() {
        loadScene("dashboard-view.fxml", registrarAtencionButton);
    }

    @FXML
    private void onAdminClientesClick() {
        loadScene("admin-clientes-view.fxml", adminClientesButton);
    }

    @FXML
    private void onAdminEmpleadosClick() {
        loadScene("admin-empleados-view.fxml", adminEmpleadosButton);
    }

    @FXML
    private void onAdminServiciosClick() {
        loadScene("admin-servicios-view.fxml", adminServiciosButton);
    }

    @FXML
    private void onReporteProductividadClick() {
        loadScene("reporte-productividad-view.fxml", reporteProductividadButton);
    }

    @FXML
    private void onReporteGeneralClick() {
        loadScene("reporte-view.fxml", reporteGeneralButton);
    }

    @FXML
    private void onReporteClienteClick() {
        loadScene("reporte-cliente-view.fxml", reporteClienteButton);
    }

    // --- MÉTODO GENÉRICO PARA CAMBIAR DE VISTA ---
    private void loadScene(String fxmlFile, Button boton) {
        try {
            String fxmlPath = "/com/example/sistemadellamadas/" + fxmlFile;
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = boton.getScene();
            Stage stage = (Stage) boton.getScene().getWindow();
            scene.setRoot(root);
            stage.setFullScreen(true);
        } catch (IOException e) {
            System.err.println("Error al cargar la vista " + fxmlFile + ": " + e.getMessage());
        }
    }
}