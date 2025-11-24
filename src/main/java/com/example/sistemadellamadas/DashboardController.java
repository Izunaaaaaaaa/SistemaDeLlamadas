package com.example.sistemadellamadas;

import com.example.sistemadellamadas.db.DatabaseConnection;
import com.example.sistemadellamadas.db.ClienteDAO;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    private static class ItemModel {
        private final int id;
        private final String name;

        public ItemModel(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }
        public String getName() { return name; }

        @Override
        public String toString() { return name; }
    }

    @FXML private TextField clienteSearchField;
    @FXML private ListView<ItemModel> clienteListView;
    @FXML private Label clienteSeleccionadoLabel;
    @FXML private ComboBox<ItemModel> servicioComboBox;
    @FXML private ComboBox<String> estadoComboBox;
    @FXML private TextArea descripcionTextArea;
    @FXML private TextArea solucionTextArea;
    @FXML private Button guardarButton;
    @FXML private Button backButton;

    private int clienteIDSeleccionado = -1;
    private final ClienteDAO clienteDAO = new ClienteDAO();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        cargarDatosIniciales();
        loadServices();

        clienteSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() >= 2) {
                searchClients(newValue);
            } else {
                clienteListView.getItems().clear();
                clienteListView.setVisible(false);
            }
        });

        clienteListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                clienteIDSeleccionado = newVal.getId();
                clienteSeleccionadoLabel.setText("Cliente seleccionado: " + newVal.getName());
                clienteListView.setVisible(false);
            }
        });
        clienteListView.setVisible(false);
    }

    private void searchClients(String searchTerm) {
        String sql = "SELECT ClienteID, NombreCompleto FROM Cliente WHERE NombreCompleto LIKE ? OR ClienteID LIKE ?";
        ObservableList<ItemModel> resultados = FXCollections.observableArrayList();
        String likeQuery = "%" + searchTerm + "%";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, likeQuery);
            pstmt.setString(2, likeQuery);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                resultados.add(new ItemModel(rs.getInt("ClienteID"), rs.getString("NombreCompleto")));
            }

            clienteListView.setItems(resultados);
            clienteListView.setVisible(true);

        } catch (SQLException e) {
            System.err.println("Error al buscar clientes: " + e.getMessage());
            clienteListView.setVisible(false);
        }
    }

    private void loadServices() {
        String sql = "SELECT TipoServicioID, NombreServicio FROM TipoServicio";
        ObservableList<ItemModel> servicios = FXCollections.observableArrayList();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                servicios.add(new ItemModel(rs.getInt("TipoServicioID"), rs.getString("NombreServicio")));
            }
            servicioComboBox.setItems(servicios);

        } catch (SQLException e) {
            System.err.println("Error al cargar servicios: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error de BD al cargar servicios.");
        }
    }

    private void cargarDatosIniciales() {
        estadoComboBox.getItems().addAll("Abierto", "En Proceso", "Cerrado");
    }

    @FXML
    private void onGuardarButtonClick() {
        ItemModel servicioSeleccionado = servicioComboBox.getValue();
        String estado = estadoComboBox.getValue();
        String descripcion = descripcionTextArea.getText();
        String solucion = solucionTextArea.getText();

        if (clienteIDSeleccionado == -1 || servicioSeleccionado == null || estado == null || descripcion.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "⚠️ Por favor, complete todos los campos y SELECCIONE un cliente.");
            return;
        }

        int servicioID = servicioSeleccionado.getId();
        int empleadoID = 1;

        String sql = "INSERT INTO Atencion (ClienteID_FK, TipoServicioID_FK, EmpleadoID_FK, DescripcionProblema, SolucionBrindada, Estado, FechaHora) " +
                "VALUES (?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, clienteIDSeleccionado);
            pstmt.setInt(2, servicioID);
            pstmt.setInt(3, empleadoID);
            pstmt.setString(4, descripcion);
            pstmt.setString(5, solucion.isEmpty() ? null : solucion);
            pstmt.setString(6, estado);

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                showAlert(Alert.AlertType.INFORMATION, "✅ Atención registrada con éxito!");
                clearForm();
            } else {
                showAlert(Alert.AlertType.ERROR, "❌ Error al guardar la atención.");
            }

        } catch (SQLException e) {
            System.err.println("Error al guardar la atención en BD: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "❌ Error de conexión/SQL. Detalle: " + e.getMessage());
        }
    }

    // --- MÉTODO PARA ALERTAS SIN CERRAR LA APP ---
    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);

        // Asignar dueño para evitar minimización
        Stage owner = (Stage) guardarButton.getScene().getWindow();
        alert.initOwner(owner);

        alert.showAndWait();
    }

    private void clearForm() {
        servicioComboBox.getSelectionModel().clearSelection();
        estadoComboBox.getSelectionModel().clearSelection();
        descripcionTextArea.clear();
        solucionTextArea.clear();
        clienteSearchField.clear();
        clienteSeleccionadoLabel.setText("Cliente seleccionado: Ninguno");
        clienteIDSeleccionado = -1;
    }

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