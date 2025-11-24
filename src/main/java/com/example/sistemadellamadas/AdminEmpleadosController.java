package com.example.sistemadellamadas;

import com.example.sistemadellamadas.db.CargoDAO;
import com.example.sistemadellamadas.db.EmpleadoDAO;
import com.example.sistemadellamadas.db.InputMasks;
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
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.List;

public class AdminEmpleadosController implements Initializable {

    // --- FXML FIELDS ---
    @FXML private Button backButton;
    @FXML private TextField nombreField;
    @FXML private TextField apellidosField;
    @FXML private TextField duiField;
    @FXML private TextField telefonoField;
    @FXML private TextField direccionField;
    @FXML private ComboBox<CargoModel> cargoComboBox;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label passwordLabel;
    @FXML private Button guardarButton;
    @FXML private TextField searchField;

    // --- FXML TABLE ---
    @FXML private TableView<EmployeeModel> empleadosTable;
    @FXML private TableColumn<EmployeeModel, Integer> idColumn;
    @FXML private TableColumn<EmployeeModel, String> nombreColumn;
    @FXML private TableColumn<EmployeeModel, String> duiColumn;
    @FXML private TableColumn<EmployeeModel, String> telefonoColumn;
    @FXML private TableColumn<EmployeeModel, String> cargoColumn;
    @FXML private TableColumn<EmployeeModel, String> usernameColumn;
    @FXML private TableColumn<EmployeeModel, Void> accionesColumn; // Columna para borrar

    // --- VARIABLES DE ESTADO ---
    private final EmpleadoDAO empleadoDAO = new EmpleadoDAO();
    private final CargoDAO cargoDAO = new CargoDAO();
    private boolean esModoEdicion = false;
    private EmployeeModel empleadoAEditar = null;

    private ObservableList<EmployeeModel> masterData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 1. Configuración de las columnas
        idColumn.setCellValueFactory(new PropertyValueFactory<>("empleadoID"));
        nombreColumn.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        telefonoColumn.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        duiColumn.setCellValueFactory(new PropertyValueFactory<>("dui"));
        cargoColumn.setCellValueFactory(new PropertyValueFactory<>("cargoNombre"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));

        // 2. Configurar columna de acciones
        agregarColumnaAcciones();

        // 3. Listener de Doble Clic para edición
        empleadosTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && !empleadosTable.getSelectionModel().isEmpty()) {
                EmployeeModel empleadoSeleccionado = empleadosTable.getSelectionModel().getSelectedItem();
                cargarEmpleadoParaEdicion(empleadoSeleccionado);
            }
        });

        // 4. Cargar datos iniciales
        loadCargosData();
        loadEmployeeData();

        // 5. Configurar Filtro
        setupSearchFilter();

        // 6. Aplicar Máscaras
        InputMasks.applyDuiMask(duiField);
        InputMasks.applyPhoneMask(telefonoField);
    }

    // --- LÓGICA DE CARGA DE DATOS ---

    private void loadCargosData() {
        List<CargoModel> cargosList = cargoDAO.getAllCargos();
        cargoComboBox.setItems(FXCollections.observableArrayList(cargosList));

        cargoComboBox.setConverter(new javafx.util.StringConverter<CargoModel>() {
            @Override
            public String toString(CargoModel cargo) {
                return cargo != null ? cargo.getNombreCargo() : "";
            }
            @Override
            public CargoModel fromString(String string) {
                return null;
            }
        });
    }

    private void loadEmployeeData() {
        List<EmployeeModel> empleadosList = empleadoDAO.getAllEmpleados();
        masterData.clear();
        masterData.addAll(empleadosList);
        // No seteamos items aquí, lo hace el setupSearchFilter
    }

    // --- LÓGICA DE BÚSQUEDA ---

    private void setupSearchFilter() {
        FilteredList<EmployeeModel> filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(empleado -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (empleado.getNombres().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (empleado.getDui().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (empleado.getCargoNombre().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (empleado.getUsername().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
        });

        SortedList<EmployeeModel> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(empleadosTable.comparatorProperty());
        empleadosTable.setItems(sortedData);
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
        CargoModel selectedCargo = cargoComboBox.getSelectionModel().getSelectedItem();

        try {
            boolean exito = empleadoDAO.registrarNuevoEmpleado(
                    nombreField.getText().trim(),
                    apellidosField.getText().trim(),
                    direccionField.getText().trim(),
                    telefonoField.getText().trim(),
                    duiField.getText().trim(),
                    selectedCargo.getNombreCargo(),
                    usernameField.getText().trim(),
                    passwordField.getText()
            );

            if (exito) {
                showAlert(Alert.AlertType.INFORMATION, "Empleado y cuenta de usuario creados con éxito.");
                limpiarFormulario();
                loadEmployeeData();
            }

        } catch (SQLException e) {
            System.err.println("Error de Transacción: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error de registro: El usuario o DUI ya existe en la BD.");
        }
    }

    private void ejecutarUpdate() {
        EmployeeModel empleadoActualizado = crearModeloDesdeFormulario();

        // Transferencia de IDs
        empleadoActualizado.setEmpleadoID(empleadoAEditar.getEmpleadoID());
        empleadoActualizado.setUsuarioID(empleadoAEditar.getUsuarioID());

        // Manejo de Contraseña
        if (passwordField.getText().isEmpty()) {
            empleadoActualizado.setContrasena(empleadoAEditar.getContrasena());
        }

        if (empleadoDAO.updateEmpleado(empleadoActualizado)) {
            showAlert(Alert.AlertType.INFORMATION, "Empleado actualizado con éxito.");
            limpiarFormulario();
            loadEmployeeData();
        } else {
            showAlert(Alert.AlertType.ERROR, "Error al actualizar el empleado. DUI o Usuario ya existen.");
        }
    }

    // --- MÉTODO ÚNICO DE ELIMINAR ---
    private void eliminarEmpleado(EmployeeModel empleado) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Eliminación");
        alert.setHeaderText("¿Estás seguro de que deseas eliminar a " + empleado.getNombres() + "?");

        Stage ownerStage = (Stage) guardarButton.getScene().getWindow();
        alert.initOwner(ownerStage);

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (empleadoDAO.deleteEmpleado(empleado.getEmpleadoID(), empleado.getUsuarioID())) {
                showAlert(Alert.AlertType.INFORMATION, "Empleado y usuario eliminados correctamente.");
                loadEmployeeData();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error: No se puede eliminar. Verifique si el empleado tiene atenciones asignadas.");
            }
        }
    }

    // --- LÓGICA DE UTILIDADES ---

    private EmployeeModel crearModeloDesdeFormulario() {
        CargoModel selectedCargo = cargoComboBox.getSelectionModel().getSelectedItem();
        int cargoId = selectedCargo != null ? selectedCargo.getCargoID() : -1;
        String cargoNombre = selectedCargo != null ? selectedCargo.getNombreCargo() : "";

        return new EmployeeModel(
                0,
                nombreField.getText().trim(),
                apellidosField.getText().trim(),
                duiField.getText().trim(),
                telefonoField.getText().trim(),
                direccionField.getText().trim(),
                cargoId,
                cargoNombre,
                0,
                usernameField.getText().trim(),
                passwordField.getText()
        );
    }

    private boolean validarCampos() {
        if (nombreField.getText().trim().isEmpty() ||
                apellidosField.getText().trim().isEmpty() ||
                direccionField.getText().trim().isEmpty() ||
                duiField.getText().trim().isEmpty() ||
                telefonoField.getText().trim().isEmpty() ||
                cargoComboBox.getSelectionModel().isEmpty() ||
                usernameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Todos los campos son obligatorios, excepto la Contraseña en modo Edición.");
            return false;
        }
        if (!esModoEdicion && passwordField.getText().length() < 4) {
            showAlert(Alert.AlertType.WARNING, "La contraseña debe tener al menos 4 caracteres.");
            return false;
        }
        return true;
    }

    private void cargarEmpleadoParaEdicion(EmployeeModel empleado) {
        esModoEdicion = true;
        empleadoAEditar = empleado;

        nombreField.setText(empleado.getNombres());
        apellidosField.setText(empleado.getApellidos());
        duiField.setText(empleado.getDui());
        telefonoField.setText(empleado.getTelefono());
        direccionField.setText(empleado.getDireccion());

        for (CargoModel c : cargoComboBox.getItems()) {
            if (c.getCargoID() == empleado.getCargoID()) {
                cargoComboBox.getSelectionModel().select(c);
                break;
            }
        }

        usernameField.setText(empleado.getUsername());
        passwordField.clear();
        passwordLabel.setText("Contraseña (Dejar vacío para NO cambiar):");
        guardarButton.setText("Actualizar Empleado (ID: " + empleado.getEmpleadoID() + ")");
    }

    private void limpiarFormulario() {
        nombreField.clear();
        apellidosField.clear();
        direccionField.clear();
        duiField.clear();
        telefonoField.clear();
        cargoComboBox.getSelectionModel().clearSelection();
        usernameField.clear();
        passwordField.clear();

        esModoEdicion = false;
        empleadoAEditar = null;
        passwordLabel.setText("Contraseña:");
        guardarButton.setText("Guardar Empleado");
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);

        Stage ownerStage = (Stage) guardarButton.getScene().getWindow();
        alert.initOwner(ownerStage);

        alert.showAndWait();
    }

    private void agregarColumnaAcciones() {
        TableColumn<EmployeeModel, Void> colBtn = new TableColumn("Acciones");
        colBtn.setMinWidth(100);
        colBtn.setMaxWidth(100);
        colBtn.setStyle("-fx-alignment: CENTER;");

        colBtn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteButton = new Button("Borrar");
            {
                deleteButton.setStyle("-fx-background-color: #CC66FF; -fx-text-fill: white; -fx-font-weight: bold;");
                deleteButton.setOnAction(event -> {
                    EmployeeModel empleado = getTableView().getItems().get(getIndex());
                    eliminarEmpleado(empleado);
                });
            }
            @Override
            public void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null); else setGraphic(deleteButton);
            }
        });

        // Si la columna ya existe en el FXML, la usamos. Si no, la agregamos.
        if (empleadosTable.getColumns().size() < 8) {
            empleadosTable.getColumns().add(colBtn);
        }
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
            Stage stage = (Stage) boton.getScene().getWindow();
            scene.setRoot(root);
            stage.setFullScreen(true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}