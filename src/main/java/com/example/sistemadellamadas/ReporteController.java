package com.example.sistemadellamadas;

import com.example.sistemadellamadas.db.DatabaseConnection;
import com.example.sistemadellamadas.db.ReportePDFGenerator;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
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

public class ReporteController implements Initializable {

    @FXML private Button backButton;
    @FXML private TextField searchField;
    @FXML private Label registrosLabel;
    @FXML private Button exportarPDFButton; // <-- Ahora este botón sí está conectado al código

    @FXML private TableView<AtencionReportModel> atencionesTable;
    @FXML private TableColumn<AtencionReportModel, Integer> idColumn;
    @FXML private TableColumn<AtencionReportModel, String> clienteColumn;
    @FXML private TableColumn<AtencionReportModel, String> servicioColumn;
    @FXML private TableColumn<AtencionReportModel, String> estadoColumn;
    @FXML private TableColumn<AtencionReportModel, String> fechaColumn;
    @FXML private TableColumn<AtencionReportModel, String> empleadoColumn;
    @FXML private TableColumn<AtencionReportModel, String> problemaColumn;
    @FXML private TableColumn<AtencionReportModel, String> solucionColumn;

    private ObservableList<AtencionReportModel> masterData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1. Configuración de columnas
        idColumn.setCellValueFactory(new PropertyValueFactory<>("atencionID"));
        clienteColumn.setCellValueFactory(new PropertyValueFactory<>("clienteNombre"));
        servicioColumn.setCellValueFactory(new PropertyValueFactory<>("servicioNombre"));
        estadoColumn.setCellValueFactory(new PropertyValueFactory<>("estado"));
        fechaColumn.setCellValueFactory(new PropertyValueFactory<>("fechaHora"));
        empleadoColumn.setCellValueFactory(new PropertyValueFactory<>("empleadoNombre"));
        problemaColumn.setCellValueFactory(new PropertyValueFactory<>("descripcionProblema"));
        solucionColumn.setCellValueFactory(new PropertyValueFactory<>("solucionBrindada"));

        // 2. Cargar datos desde BD
        loadAtencionesData();

        // 3. Configurar filtro de búsqueda
        setupSearchFilter();
    }

    // --- LÓGICA DE EXPORTACIÓN A PDF ---
    @FXML
    private void onExportarPDFClick() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar Reporte General");

        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
        fileChooser.setInitialFileName("Reporte_General_" + fecha + ".pdf");

        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("PDF files (*.pdf)", "*.pdf");
        fileChooser.getExtensionFilters().add(extFilter);

        File file = fileChooser.showSaveDialog(exportarPDFButton.getScene().getWindow());

        if (file != null) {
            String title = "REPORTE GENERAL DE TRANSACCIONES - " + fecha;

            boolean exito = ReportePDFGenerator.generateReport(atencionesTable, file.getAbsolutePath(), title);

            if (exito) {
                new Alert(Alert.AlertType.INFORMATION, "✅ Reporte guardado con éxito en:\n" + file.getAbsolutePath()).showAndWait();
            } else {
                new Alert(Alert.AlertType.ERROR, "❌ Error al generar el PDF. Revise la consola.").showAndWait();
            }
        }
    }

    // --- LÓGICA DE CARGA DE DATOS (JOIN para obtener los nombres) ---
    private void loadAtencionesData() {
        // Consulta compleja para unir las 4 tablas y obtener los nombres en lugar de IDs
        String sql = "SELECT " +
                "a.AtencionID, a.DescripcionProblema, a.SolucionBrindada, a.Estado, a.FechaHora, " +
                "c.NombreCompleto AS ClienteNombre, " +
                "ts.NombreServicio, " +
                "e.Nombres AS EmpleadoNombre " +
                "FROM Atencion a " +
                "JOIN Cliente c ON a.ClienteID_FK = c.ClienteID " +
                "JOIN TipoServicio ts ON a.TipoServicioID_FK = ts.TipoServicioID " +
                "JOIN Empleado e ON a.EmpleadoID_FK = e.EmpleadoID " +
                "ORDER BY a.FechaHora DESC";

        List<AtencionReportModel> atenciones = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                AtencionReportModel reporte = new AtencionReportModel(
                        rs.getInt("AtencionID"),
                        rs.getString("ClienteNombre"),
                        rs.getString("NombreServicio"),
                        rs.getString("Estado"),
                        rs.getString("FechaHora"),
                        rs.getString("EmpleadoNombre"),
                        rs.getString("DescripcionProblema"),
                        rs.getString("SolucionBrindada")
                );
                atenciones.add(reporte);
            }
            masterData.clear();
            masterData.addAll(atenciones);
            registrosLabel.setText("Total de Registros: " + masterData.size()); // Actualiza el conteo

        } catch (SQLException e) {
            System.err.println("Error al cargar datos del reporte: " + e.getMessage());
        }
    }

    // --- LÓGICA DE FILTRO (Se mantiene igual) ---
    private void setupSearchFilter() {
        FilteredList<AtencionReportModel> filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(atencion -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                // Busca en Cliente, Empleado, Servicio o ID
                if (String.valueOf(atencion.getAtencionID()).contains(lowerCaseFilter)) {
                    return true;
                } else if (atencion.getClienteNombre().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (atencion.getEmpleadoNombre().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (atencion.getEstado().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });

        SortedList<AtencionReportModel> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(atencionesTable.comparatorProperty());
        atencionesTable.setItems(sortedData);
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
            Scene scene = boton.getScene();
            Stage stage = (Stage) scene.getWindow();
            scene.setRoot(root);
            stage.setFullScreen(true);
        } catch (IOException e) {
            System.err.println("Error al cargar la vista " + fxmlFile + ": " + e.getMessage());
        }
    }
}