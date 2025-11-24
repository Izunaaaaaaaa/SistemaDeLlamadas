package com.example.sistemadellamadas;

import com.example.sistemadellamadas.db.DatabaseConnection;
import com.example.sistemadellamadas.db.ReportePDFGenerator; // Importante
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class ReporteProductividadController implements Initializable {

    @FXML private Button backButton;
    @FXML private Label registrosLabel;
    @FXML private Button exportarPDFButton; // <-- Botón de Exportación

    @FXML private TableView<EmpleadoProductividadModel> productividadTable;
    @FXML private TableColumn<EmpleadoProductividadModel, Integer> idColumn;
    @FXML private TableColumn<EmpleadoProductividadModel, String> nombreColumn;
    @FXML private TableColumn<EmpleadoProductividadModel, Integer> totalColumn;
    @FXML private TableColumn<EmpleadoProductividadModel, Integer> cerradasColumn;
    @FXML private TableColumn<EmpleadoProductividadModel, Integer> abiertasColumn;
    @FXML private TableColumn<EmpleadoProductividadModel, String> tasaColumn;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1. Configuración de columnas
        idColumn.setCellValueFactory(new PropertyValueFactory<>("empleadoID"));
        nombreColumn.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalAtenciones"));
        cerradasColumn.setCellValueFactory(new PropertyValueFactory<>("atencionesCerradas"));
        abiertasColumn.setCellValueFactory(new PropertyValueFactory<>("atencionesAbiertas"));
        tasaColumn.setCellValueFactory(new PropertyValueFactory<>("tasaResolucion"));

        // 2. Cargar datos del reporte
        loadProductividadReport();
    }

    // --- LÓGICA DE EXPORTACIÓN A PDF ---
    @FXML
    private void onExportarPDFClick() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Reporte de Productividad");

        // Sugerir un nombre de archivo
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
        fileChooser.setInitialFileName("Reporte_Productividad_" + fecha + ".pdf");

        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("PDF files (*.pdf)", "*.pdf");
        fileChooser.getExtensionFilters().add(extFilter);

        // Obtener la ventana actual
        Stage stage = (Stage) exportarPDFButton.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            String title = "REPORTE DE PRODUCTIVIDAD DE EMPLEADOS - " + fecha;

            // Llamar al generador de PDF usando la tabla de productividad
            boolean exito = ReportePDFGenerator.generateReport(productividadTable, file.getAbsolutePath(), title);

            if (exito) {
                new Alert(Alert.AlertType.INFORMATION, "✅ Reporte guardado con éxito en:\n" + file.getAbsolutePath()).showAndWait();
            } else {
                new Alert(Alert.AlertType.ERROR, "❌ Error al generar el PDF. Revise la consola.").showAndWait();
            }
        }
    }

    // --- LÓGICA DE CARGA DE DATOS ---
    private void loadProductividadReport() {
        // Consulta SQL con GROUP BY para agregar el rendimiento de cada empleado
        String sql = "SELECT " +
                "e.EmpleadoID, " +
                "e.Nombres AS NombreCompleto, " +
                "COUNT(a.AtencionID) AS TotalAtenciones, " +
                "SUM(CASE WHEN a.Estado = 'Cerrado' THEN 1 ELSE 0 END) AS AtencionesCerradas, " +
                "SUM(CASE WHEN a.Estado = 'Abierto' THEN 1 ELSE 0 END) AS AtencionesAbiertas " +
                "FROM Empleado e " +
                "LEFT JOIN Atencion a ON e.EmpleadoID = a.EmpleadoID_FK " +
                "GROUP BY e.EmpleadoID, e.Nombres " +
                "ORDER BY TotalAtenciones DESC";

        ObservableList<EmpleadoProductividadModel> data = FXCollections.observableArrayList();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                EmpleadoProductividadModel reporte = new EmpleadoProductividadModel(
                        rs.getInt("EmpleadoID"),
                        rs.getString("NombreCompleto"),
                        rs.getInt("TotalAtenciones"),
                        rs.getInt("AtencionesCerradas"),
                        rs.getInt("AtencionesAbiertas")
                );
                data.add(reporte);
            }

            productividadTable.setItems(data);
            registrosLabel.setText("Total de Empleados: " + data.size());

        } catch (SQLException e) {
            System.err.println("Error al cargar reporte de productividad: " + e.getMessage());
        }
    }

    // --- LÓGICA DE NAVEGACIÓN ---

    @FXML
    private void onBackButtonClick() {
        // Asume que backButton es la referencia para loadScene
        loadScene("main-menu-view.fxml", backButton);
    }

    private void loadScene(String fxmlFile, Button boton) {
        try {
            String fxmlPath = "/com/example/sistemadellamadas/" + fxmlFile;
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) boton.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setFullScreen(true);
        } catch (IOException e) {
            System.err.println("Error al cargar la vista " + fxmlFile + ": " + e.getMessage());
        }
    }
}