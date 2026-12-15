package cl.duoc.taller.controller;

import cl.duoc.taller.app.App;
import cl.duoc.taller.dao.OrdenServicioDAO;
import cl.duoc.taller.dao.OrdenServicioDaoMySQL;
import cl.duoc.taller.dao.PersistenciaException;
import cl.duoc.taller.database.DatabaseConnection;
import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.model.OrdenServicio;
import cl.duoc.taller.util.ExportadorCsv;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

/**
 * Vista principal: tabla de órdenes, filtro por estado y navegación al
 * formulario de órdenes y a la gestión de vehículos.
 * Accede a los datos únicamente a través de la interfaz OrdenServicioDAO.
 */
public class MainController {

    private final OrdenServicioDAO ordenDao = new OrdenServicioDaoMySQL();
    private final ObservableList<OrdenServicio> ordenes = FXCollections.observableArrayList();

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<EstadoOrden> cbFiltroEstado;
    @FXML private Label lblPendientes;
    @FXML private Label lblEnProceso;
    @FXML private Label lblTerminadas;
    @FXML private Label lblEntregadas;
    @FXML private Label lblFacturado;
    @FXML private TableView<OrdenServicio> tabla;
    @FXML private TableColumn<OrdenServicio, Integer> colId;
    @FXML private TableColumn<OrdenServicio, String> colPatente;
    @FXML private TableColumn<OrdenServicio, String> colVehiculo;
    @FXML private TableColumn<OrdenServicio, String> colTipo;
    @FXML private TableColumn<OrdenServicio, String> colIngreso;
    @FXML private TableColumn<OrdenServicio, String> colEntrega;
    @FXML private TableColumn<OrdenServicio, String> colEstado;
    @FXML private TableColumn<OrdenServicio, String> colTotal;
    @FXML private Label lblMensaje;
    @FXML private Label lblEstadoConexion;

    @FXML
    private void initialize() {
        cbFiltroEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cbFiltroEstado.valueProperty().addListener((obs, anterior, actual) -> cargarTabla());
        // La búsqueda se aplica mientras se escribe.
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> cargarTabla());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehiculo().getPatente()));
        colVehiculo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getVehiculo().getMarca() + " " + c.getValue().getVehiculo().getModelo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colIngreso.setCellValueFactory(c -> new SimpleStringProperty(formatear(c.getValue().getFechaIngreso())));
        colEntrega.setCellValueFactory(c -> new SimpleStringProperty(formatear(c.getValue().getFechaEntregaEstimada())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        // Polimorfismo: cada subclase calcula su total a su manera.
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(Mensajes.pesos(c.getValue().calcularTotal())));

        tabla.setItems(ordenes);
        tabla.setPlaceholder(new Label("No hay órdenes para mostrar."));
        tabla.setRowFactory(tv -> {
            TableRow<OrdenServicio> fila = new TableRow<>();
            fila.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !fila.isEmpty()) {
                    onEditar();
                }
            });
            return fila;
        });

        lblEstadoConexion.setText(DatabaseConnection.describir());
        cargarTabla();
        cargarResumen();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onNueva() {
        if (abrirFormulario(null)) {
            recargarTodo();
            Mensajes.exito(lblMensaje, "Orden registrada correctamente.");
        }
    }

    @FXML
    private void onEditar() {
        OrdenServicio seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Mensajes.error(lblMensaje, "Selecciona una orden de la tabla para editar.");
            return;
        }
        if (!seleccionada.isEditable()) {
            Mensajes.error(lblMensaje, "La orden #" + seleccionada.getId()
                    + " ya fue entregada al cliente y no se puede modificar.");
            return;
        }
        if (abrirFormulario(seleccionada)) {
            recargarTodo();
            Mensajes.exito(lblMensaje, "Orden #" + seleccionada.getId() + " actualizada correctamente.");
        }
    }

    @FXML
    private void onEliminar() {
        OrdenServicio seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Mensajes.error(lblMensaje, "Selecciona una orden de la tabla para eliminar.");
            return;
        }
        if (!Mensajes.confirmar("Confirmar eliminación", "¿Seguro que deseas eliminar la orden #"
                + seleccionada.getId() + " del vehículo " + seleccionada.getVehiculo().getPatente() + "?")) {
            Mensajes.info(lblMensaje, "Eliminación cancelada.");
            return;
        }
        try {
            ordenDao.eliminar(seleccionada.getId());
            recargarTodo();
            Mensajes.exito(lblMensaje, "Orden #" + seleccionada.getId() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onVehiculos() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/taller/view/vehiculo-view.fxml"));
            Stage ventana = crearVentanaModal(loader.load(), "Gestión de vehículos");
            ventana.showAndWait();
            recargarTodo();  // los datos de un vehículo pudieron cambiar
        } catch (IOException e) {
            Mensajes.error(lblMensaje, "No se pudo abrir la vista de vehículos: " + e.getMessage());
        }
    }

    @FXML
    private void onQuitarFiltro() {
        txtBuscar.clear();
        cbFiltroEstado.setValue(null);  // los listeners vuelven a cargar la tabla
    }

    @FXML
    private void onAvanzarEstado() {
        OrdenServicio sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            Mensajes.error(lblMensaje, "Selecciona una orden de la tabla para avanzar su estado.");
            return;
        }
        EstadoOrden nuevo;
        try {
            nuevo = sel.getEstado().siguiente();
        } catch (IllegalStateException e) {
            Mensajes.error(lblMensaje, "La orden #" + sel.getId() + " ya fue entregada; no se puede avanzar más.");
            return;
        }
        if (nuevo == EstadoOrden.ENTREGADA && !Mensajes.confirmar("Confirmar entrega",
                "Al marcar la orden #" + sel.getId() + " como Entregada ya no se podrá editar. ¿Continuar?")) {
            Mensajes.info(lblMensaje, "Cambio de estado cancelado.");
            return;
        }
        try {
            ordenDao.actualizarEstado(sel.getId(), nuevo);
            recargarTodo();
            Mensajes.exito(lblMensaje, "Orden #" + sel.getId() + ": " + sel.getEstado() + " → " + nuevo + ".");
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onExportar() {
        if (ordenes.isEmpty()) {
            Mensajes.error(lblMensaje, "No hay órdenes en la tabla para exportar.");
            return;
        }
        FileChooser selector = new FileChooser();
        selector.setTitle("Exportar órdenes a CSV");
        selector.setInitialFileName("ordenes_" + LocalDate.now() + ".csv");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo CSV", "*.csv"));
        File archivo = selector.showSaveDialog(tabla.getScene().getWindow());
        if (archivo == null) {
            Mensajes.info(lblMensaje, "Exportación cancelada.");
            return;
        }
        try {
            ExportadorCsv.exportar(ordenes, archivo.toPath());
            Mensajes.exito(lblMensaje, ordenes.size() + " órdenes exportadas a " + archivo.getName() + ".");
        } catch (IOException e) {
            Mensajes.error(lblMensaje, "No se pudo exportar el archivo: " + e.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        recargarTodo();
        Mensajes.info(lblMensaje, "Datos actualizados desde la base de datos.");
    }

    // ---------------------------------------------------------------- apoyo

    private void recargarTodo() {
        cargarTabla();
        cargarResumen();
    }

    /**
     * Resumen superior: la cantidad por estado se calcula en MySQL (COUNT ... GROUP BY)
     * y el monto facturado se suma en Java con calcularTotal() de cada orden entregada.
     */
    private void cargarResumen() {
        try {
            Map<EstadoOrden, Integer> conteo = ordenDao.contarPorEstado();
            lblPendientes.setText(String.valueOf(conteo.get(EstadoOrden.PENDIENTE)));
            lblEnProceso.setText(String.valueOf(conteo.get(EstadoOrden.EN_PROCESO)));
            lblTerminadas.setText(String.valueOf(conteo.get(EstadoOrden.TERMINADA)));
            lblEntregadas.setText(String.valueOf(conteo.get(EstadoOrden.ENTREGADA)));
            double facturado = ordenDao.buscar(null, EstadoOrden.ENTREGADA).stream()
                    .mapToDouble(OrdenServicio::calcularTotal)
                    .sum();
            lblFacturado.setText(Mensajes.pesos(facturado));
        } catch (PersistenciaException e) {
            for (Label lbl : new Label[]{lblPendientes, lblEnProceso, lblTerminadas, lblEntregadas, lblFacturado}) {
                lbl.setText("—");
            }
        }
    }

    /** Vuelve a leer las órdenes desde MySQL, aplicando la búsqueda y el filtro de estado. */
    private void cargarTabla() {
        try {
            ordenes.setAll(ordenDao.buscar(txtBuscar.getText(), cbFiltroEstado.getValue()));
        } catch (PersistenciaException e) {
            ordenes.clear();
            Mensajes.error(lblMensaje, "Error al leer la información: " + e.getMessage());
        }
    }

    /**
     * Abre el formulario de orden como ventana modal.
     * @return true si el usuario guardó cambios.
     */
    private boolean abrirFormulario(OrdenServicio orden) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/taller/view/orden-form.fxml"));
            Parent raiz = loader.load();
            OrdenFormController form = loader.getController();
            form.prepararFormulario(orden);
            Stage ventana = crearVentanaModal(raiz, orden == null ? "Nueva orden de servicio"
                    : "Editar orden #" + orden.getId());
            ventana.showAndWait();
            return form.isGuardado();
        } catch (IOException e) {
            Mensajes.error(lblMensaje, "No se pudo abrir el formulario: " + e.getMessage());
            return false;
        }
    }

    private Stage crearVentanaModal(Parent raiz, String titulo) {
        Stage ventana = new Stage();
        ventana.initOwner(tabla.getScene().getWindow());
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(titulo);
        Scene escena = new Scene(raiz);
        escena.getStylesheets().addAll(tabla.getScene().getStylesheets());
        ventana.setScene(escena);
        return ventana;
    }

    private String formatear(LocalDate fecha) {
        return fecha == null ? "—" : fecha.format(Mensajes.FORMATO_FECHA);
    }
}
