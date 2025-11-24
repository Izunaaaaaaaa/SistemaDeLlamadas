package com.example.sistemadellamadas;

import com.example.sistemadellamadas.db.ClienteDAO;
import com.example.sistemadellamadas.db.InputMasks; // IMPORTANTE: Máscaras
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
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class AdminClientesController implements Initializable {

    // --- FXML FIELDS (FORMULARIO Y BÚSQUEDA) ---
    @FXML private Button backButton;
    @FXML private TextField nombreField;
    @FXML private TextField telefonoField;
    @FXML private TextField direccionField;
    @FXML private TextField emailField;
    @FXML private TextField duiField;
    @FXML private Button guardarButton;
    @FXML private TextField searchField;

    // --- FXML TABLE ---
    @FXML private TableView<ClientModel> clientesTable;
    @FXML private TableColumn<ClientModel, Integer> idColumn;
    @FXML private TableColumn<ClientModel, String> nombreColumn;
    @FXML private TableColumn<ClientModel, String> telefonoColumn;
    @FXML private TableColumn<ClientModel, String> direccionColumn;
    @FXML private TableColumn<ClientModel, String> emailColumn;
    @FXML private TableColumn<ClientModel, String> duiColumn;

    // --- VARIABLES DE ESTADO ---
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private boolean esModoEdicion = false;
    private ClientModel clienteAEditar = null;

    private ObservableList<ClientModel> masterData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1. Configuración de las columnas
        idColumn.setCellValueFactory(new PropertyValueFactory<>("clienteID"));
        nombreColumn.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        telefonoColumn.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        direccionColumn.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        duiColumn.setCellValueFactory(new PropertyValueFactory<>("dui"));

        // 2. Añadir la columna de ACCIONES (Borrar)
        agregarColumnaAcciones();

        // 3. Añadir el Listener de Doble Clic para edición
        clientesTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && (!clientesTable.getSelectionModel().isEmpty())) {
                ClientModel clienteSeleccionado = clientesTable.getSelectionModel().getSelectedItem();
                cargarClienteParaEdicion(clienteSeleccionado);
            }
        });

        // 4. Configurar búsqueda y carga de datos
        setupSearchFilter();
        loadClientData();

        // --- APLICAR MÁSCARAS ---
        InputMasks.applyDuiMask(duiField);
        InputMasks.applyPhoneMask(telefonoField);
    }

    // --- LÓGICA CRUD ---

    @FXML
    private void onGuardarClick() {
        if (validarCampos()) {
            if (esModoEdicion) {
                ejecutarUpdate();
            } else {
                ejecutarInsert();
            }
        }
    }

    private void ejecutarInsert() {
        ClientModel nuevoCliente = crearModeloDesdeFormulario();

        if (clienteDAO.insertClient(nuevoCliente)) {
            showAlert(Alert.AlertType.INFORMATION, "Cliente registrado con éxito.");
            limpiarFormulario();
            loadClientData();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error al registrar el cliente. Puede que el DUI ya exista.");
        }
    }

    private void ejecutarUpdate() {
        ClientModel clienteActualizado = crearModeloDesdeFormulario();
        clienteActualizado.setClienteID(clienteAEditar.getClienteID());

        if (clienteDAO.updateClient(clienteActualizado)) {
            showAlert(Alert.AlertType.INFORMATION, "Cliente actualizado con éxito.");
            limpiarFormulario();
            loadClientData();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error al actualizar el cliente. Revise la BD.");
        }
    }

    private void eliminarCliente(ClientModel cliente) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "¿Estás seguro de que deseas eliminar a " + cliente.getNombreCompleto() + "?");

        // FIX: Asignar dueño para evitar cierre (Confirmación)
        Stage ownerStage = (Stage) guardarButton.getScene().getWindow();
        alert.initOwner(ownerStage);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (clienteDAO.deleteClient(cliente.getClienteID())) {
                showAlert(Alert.AlertType.INFORMATION, "Cliente eliminado correctamente.");
                loadClientData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error: No se puede eliminar. El cliente tiene atenciones registradas.");
            }
        }
    }

    // --- LÓGICA DE UTILIDADES Y ESTADO ---

    // FIX: Método showAlert mejorado para evitar cierre
    private void showAlert(Alert.AlertType type, String message) {
        Alert a = new Alert(type, message);
        a.setHeaderText(null);

        Stage ownerStage = (Stage) guardarButton.getScene().getWindow();
        a.initOwner(ownerStage); // FIX CRUCIAL: Asignar el dueño

        a.showAndWait();
    }

    private ClientModel crearModeloDesdeFormulario() {
        return new ClientModel(
                nombreField.getText().trim(),
                direccionField.getText().trim(),
                telefonoField.getText().trim(),
                emailField.getText().trim(),
                duiField.getText().trim()
        );
    }

    private boolean validarCampos() {
        return !nombreField.getText().trim().isEmpty() &&
                !telefonoField.getText().trim().isEmpty() &&
                !duiField.getText().trim().isEmpty();
    }

    private void cargarClienteParaEdicion(ClientModel cliente) {
        esModoEdicion = true;
        clienteAEditar = cliente;

        nombreField.setText(cliente.getNombreCompleto());
        telefonoField.setText(cliente.getTelefono());
        direccionField.setText(cliente.getDireccion());
        emailField.setText(cliente.getEmail());
        duiField.setText(cliente.getDui());

        guardarButton.setText("Actualizar Cliente (ID: " + cliente.getClienteID() + ")");
    }

    private void limpiarFormulario() {
        nombreField.clear();
        telefonoField.clear();
        direccionField.clear();
        emailField.clear();
        duiField.clear();

        esModoEdicion = false;
        clienteAEditar = null;
        guardarButton.setText("Guardar Cliente");
    }

    private void loadClientData() {
        List<ClientModel> clientesList = clienteDAO.getAllClients();
        masterData.clear();
        masterData.addAll(clientesList);
    }

    private void setupSearchFilter() {
        FilteredList<ClientModel> filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(cliente -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                String lowerCaseFilter = newValue.toLowerCase();

                if (cliente.getNombreCompleto().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (cliente.getDui().contains(lowerCaseFilter)) {
                    return true;
                } else if (cliente.getTelefono().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });

        SortedList<ClientModel> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(clientesTable.comparatorProperty());
        clientesTable.setItems(sortedData);
    }

    private void agregarColumnaAcciones() {
        TableColumn<ClientModel, Void> colBtn = new TableColumn("Acciones");
        colBtn.setStyle("-fx-alignment: CENTER;");

        colBtn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteButton = new Button("Borrar");

            {
                deleteButton.setStyle("-fx-background-color: #CC66FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 8 3 8;");
                deleteButton.setOnAction(event -> {
                    ClientModel cliente = getTableView().getItems().get(getIndex());
                    eliminarCliente(cliente);
                });
            }

            @Override
            public void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null); else setGraphic(deleteButton);
            }
        });

        clientesTable.getColumns().add(colBtn);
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
            Stage stage = (Stage) boton.getScene().getWindow();
            scene.setRoot(root);
            stage.setFullScreen(true);
        } catch (IOException e) { System.err.println("Error al cargar la vista " + fxmlFile + ": " + e.getMessage()); }
    }
}