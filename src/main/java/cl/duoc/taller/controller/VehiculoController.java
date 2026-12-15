package cl.duoc.taller.controller;

import cl.duoc.taller.dao.PersistenciaException;
import cl.duoc.taller.dao.VehiculoDAO;
import cl.duoc.taller.dao.VehiculoDaoMySQL;
import cl.duoc.taller.model.Vehiculo;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Vista de vehículos: formulario y tabla con CRUD completo.
 * Accede a los datos únicamente a través de la interfaz VehiculoDAO.
 */
public class VehiculoController {

    private final VehiculoDAO dao = new VehiculoDaoMySQL();
    private final ObservableList<Vehiculo> vehiculos = FXCollections.observableArrayList();

    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPropietario;
    @FXML private TextField txtTelefono;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private TableColumn<Vehiculo, String> colTelefono;
    @FXML private Label lblMensaje;

    /** Vehículo que se edita; null cuando el formulario registra uno nuevo. */
    private Vehiculo enEdicion;

    @FXML
    private void initialize() {
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnio()));
        colPropietario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPropietario()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        tabla.setItems(vehiculos);
        tabla.setPlaceholder(new Label("No hay vehículos registrados."));
        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onGuardar() {
        Vehiculo vehiculo;
        try {
            int anio = Mensajes.leerEntero(txtAnio.getText(), "Año: debe ser un número entero.");
            vehiculo = new Vehiculo(txtPatente.getText(), txtMarca.getText(), txtModelo.getText(),
                    anio, txtPropietario.getText(), txtTelefono.getText());
        } catch (IllegalArgumentException e) {
            Mensajes.error(lblMensaje, e.getMessage());
            return;
        }
        try {
            if (enEdicion == null) {
                dao.insertar(vehiculo);
                Mensajes.exito(lblMensaje, "Vehículo " + vehiculo.getPatente() + " registrado correctamente.");
            } else {
                dao.actualizar(vehiculo);
                Mensajes.exito(lblMensaje, "Vehículo " + vehiculo.getPatente() + " actualizado correctamente.");
            }
            limpiarFormulario();
            cargarTabla();
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Vehiculo sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Mensajes.error(lblMensaje, "Selecciona un vehículo de la tabla para editar.");
            return;
        }
        enEdicion = sel;
        txtPatente.setText(sel.getPatente());
        txtPatente.setDisable(true);   // la patente es la clave primaria
        txtMarca.setText(sel.getMarca());
        txtModelo.setText(sel.getModelo());
        txtAnio.setText(String.valueOf(sel.getAnio()));
        txtPropietario.setText(sel.getPropietario());
        txtTelefono.setText(sel.getTelefono());
        btnGuardar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        Mensajes.info(lblMensaje, "Editando " + sel.getPatente() + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        Mensajes.info(lblMensaje, "Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Vehiculo sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Mensajes.error(lblMensaje, "Selecciona un vehículo de la tabla para eliminar.");
            return;
        }
        if (!Mensajes.confirmar("Confirmar eliminación", "¿Seguro que deseas eliminar el vehículo "
                + sel.getPatente() + "?")) {
            Mensajes.info(lblMensaje, "Eliminación cancelada.");
            return;
        }
        try {
            dao.eliminar(sel.getPatente());
            limpiarFormulario();
            cargarTabla();
            Mensajes.exito(lblMensaje, "Vehículo " + sel.getPatente() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onCerrar() {
        tabla.getScene().getWindow().hide();
    }

    private void cargarTabla() {
        try {
            vehiculos.setAll(dao.listarTodos());
        } catch (PersistenciaException e) {
            vehiculos.clear();
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtPatente.clear();
        txtPatente.setDisable(false);
        txtMarca.clear();
        txtModelo.clear();
        txtAnio.clear();
        txtPropietario.clear();
        txtTelefono.clear();
        btnGuardar.setText("Registrar");
        btnCancelar.setDisable(true);
        tabla.getSelectionModel().clearSelection();
    }
}
