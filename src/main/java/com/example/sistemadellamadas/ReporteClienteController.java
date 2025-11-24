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
import java.util.ResourceBundle;

public class ReporteClienteController implements Initializable {

    @FXML private Button backButton;
    @FXML private Label registrosLabel;
    @FXML private TableView<ClienteAnalisisModel> analisisTable;
    @FXML private TableColumn<ClienteAnalisisModel, String> nombreColumn;
    @FXML private TableColumn<ClienteAnalisisModel, Integer> totalColumn;
    @FXML private TableColumn<ClienteAnalisisModel, Integer> serviciosColumn;
    @FXML private TableColumn<ClienteAnalisisModel, String> primerRegistroColumn;

    @FXML private Button exportarPDFButton; // <-- Botón de Exportación

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1. Configuración de columnas
        nombreColumn.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalAtenciones"));
        serviciosColumn.setCellValueFactory(new PropertyValueFactory<>("totalServicios"));
        primerRegistroColumn.setCellValueFactory(new PropertyValueFactory<>("primerRegistro"));

        // 2. Cargar datos del reporte
        loadClienteAnalisisReport();
    }

    // --- LÓGICA DE CARGA DE DATOS (GROUP BY Cliente) ---
    private void loadClienteAnalisisReport() {
        // Consulta SQL: Agrupa por cliente, cuenta el total de atenciones,
        // cuenta cuántos servicios diferentes ha solicitado
        String sql = "SELECT " +
                "c.NombreCompleto, " +
                "COUNT(a.AtencionID) AS TotalAtenciones, " +
                "COUNT(DISTINCT a.TipoServicioID_FK) AS ServiciosDiferentes, " +
                "MIN(a.FechaHora) AS PrimerRegistro " +
                "FROM Cliente c " +
                "JOIN Atencion a ON c.ClienteID = a.ClienteID_FK " +
                "GROUP BY c.ClienteID, c.NombreCompleto " +
                "ORDER BY TotalAtenciones DESC";

        ObservableList<ClienteAnalisisModel> data = FXCollections.observableArrayList();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                ClienteAnalisisModel reporte = new ClienteAnalisisModel(
                        rs.getString("NombreCompleto"),
                        rs.getInt("TotalAtenciones"),
                        rs.getInt("ServiciosDiferentes"),
                        rs.getString("PrimerRegistro")
                );
                data.add(reporte);
            }

            analisisTable.setItems(data);
            registrosLabel.setText("Clientes con Atenciones: " + data.size());

        } catch (SQLException e) {
            System.err.println("Error al cargar reporte de análisis de clientes: " + e.getMessage());
        }
    }

    // --- LÓGICA DE EXPORTACIÓN A PDF (NUEVA FUNCIÓN) ---
    @FXML
    private void onExportarPDFClick() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Reporte de Análisis de Clientes");

        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
        fileChooser.setInitialFileName("Reporte_Clientes_" + fecha + ".pdf");

        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("PDF files (*.pdf)", "*.pdf");
        fileChooser.getExtensionFilters().add(extFilter);

        // Obtener la ventana actual
        Stage stage = (Stage) exportarPDFButton.getScene().getWindow();
        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            String title = "REPORTE DE ANÁLISIS DE CLIENTES - " + fecha;

            // Llamar al generador de PDF
            boolean exito = ReportePDFGenerator.generateReport(analisisTable, file.getAbsolutePath(), title);

            if (exito) {
                new Alert(Alert.AlertType.INFORMATION, "✅ Reporte guardado con éxito en:\n" + file.getAbsolutePath()).showAndWait();
            } else {
                new Alert(Alert.AlertType.ERROR, "❌ Error al generar el PDF. Revise la consola.").showAndWait();
            }
        }
    }


    // --- LÓGICA DE NAVEGACIÓN ---

    @FXML
    private void onBackButtonClick() {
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