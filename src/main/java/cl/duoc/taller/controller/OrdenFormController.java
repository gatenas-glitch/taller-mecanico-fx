package cl.duoc.taller.controller;

import cl.duoc.taller.dao.OrdenServicioDAO;
import cl.duoc.taller.dao.OrdenServicioDaoMySQL;
import cl.duoc.taller.dao.PersistenciaException;
import cl.duoc.taller.dao.VehiculoDAO;
import cl.duoc.taller.dao.VehiculoDaoMySQL;
import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.model.OrdenMantencion;
import cl.duoc.taller.model.OrdenReparacion;
import cl.duoc.taller.model.OrdenServicio;
import cl.duoc.taller.model.Vehiculo;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Formulario para registrar o editar una orden de servicio.
 * Muestra los campos propios de Mantención o Reparación según el tipo elegido.
 */
public class OrdenFormController {

    private final OrdenServicioDAO ordenDao = new OrdenServicioDaoMySQL();
    private final VehiculoDAO vehiculoDao = new VehiculoDaoMySQL();

    @FXML private ComboBox<Vehiculo> cbVehiculo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<EstadoOrden> cbEstado;
    @FXML private DatePicker dpIngreso;
    @FXML private DatePicker dpEntrega;
    @FXML private TextArea txtDescripcion;
    @FXML private TextField txtRepuestos;
    @FXML private GridPane panelMantencion;
    @FXML private TextField txtKilometraje;
    @FXML private TextField txtTarifaFija;
    @FXML private GridPane panelReparacion;
    @FXML private TextField txtHoras;
    @FXML private TextField txtValorHora;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    /** Orden que se edita; null cuando se registra una nueva. */
    private OrdenServicio enEdicion;
    private boolean guardado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(OrdenMantencion.TIPO, OrdenReparacion.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        configurarFormatoFecha(dpIngreso);
        configurarFormatoFecha(dpEntrega);

        // Recalcula el total cada vez que cambia un campo numérico.
        for (TextField campo : new TextField[]{txtRepuestos, txtTarifaFija, txtHoras, txtValorHora}) {
            campo.textProperty().addListener((obs, anterior, actual) -> actualizarTotal());
        }
        try {
            cbVehiculo.setItems(FXCollections.observableArrayList(vehiculoDao.listarTodos()));
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    /** Lo llama MainController antes de mostrar la ventana. */
    public void prepararFormulario(OrdenServicio orden) {
        enEdicion = orden;
        if (orden == null) {
            cbTipo.setValue(OrdenMantencion.TIPO);
            cbEstado.setValue(EstadoOrden.PENDIENTE);
            dpIngreso.setValue(LocalDate.now());
            txtRepuestos.setText("0");
            return;
        }
        // Selecciona el mismo vehículo por patente (son objetos distintos en memoria).
        cbVehiculo.getItems().stream()
                .filter(v -> v.getPatente().equals(orden.getVehiculo().getPatente()))
                .findFirst()
                .ifPresent(cbVehiculo::setValue);
        cbTipo.setValue(orden.getTipo());
        cbTipo.setDisable(true);   // el tipo no cambia al editar
        cbEstado.setValue(orden.getEstado());
        dpIngreso.setValue(orden.getFechaIngreso());
        dpEntrega.setValue(orden.getFechaEntregaEstimada());
        txtDescripcion.setText(orden.getDescripcion());
        txtRepuestos.setText(sinDecimales(orden.getCostoRepuestos()));
        if (orden instanceof OrdenMantencion m) {
            txtKilometraje.setText(String.valueOf(m.getKilometraje()));
            txtTarifaFija.setText(sinDecimales(m.getTarifaFija()));
        } else if (orden instanceof OrdenReparacion r) {
            txtHoras.setText(String.valueOf(r.getHorasTrabajo()));
            txtValorHora.setText(sinDecimales(r.getValorHora()));
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void onGuardar() {
        OrdenServicio orden;
        try {
            orden = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            Mensajes.error(lblMensaje, e.getMessage());
            return;
        }
        try {
            if (enEdicion == null) {
                ordenDao.insertar(orden);
            } else {
                orden.setId(enEdicion.getId());
                ordenDao.actualizar(orden);
            }
            guardado = true;
            cerrar();
        } catch (PersistenciaException e) {
            Mensajes.error(lblMensaje, e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ---------------------------------------------------------------- apoyo

    /** Lee y valida los controles; el modelo lanza IllegalArgumentException si algo no cumple. */
    private OrdenServicio crearDesdeFormulario() {
        Vehiculo vehiculo = cbVehiculo.getValue();
        if (vehiculo == null) {
            throw new IllegalArgumentException("Selecciona el vehículo de la orden.");
        }
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de orden.");
        }
        LocalDate ingreso = leerFecha(dpIngreso, "Fecha de ingreso");
        LocalDate entrega = leerFecha(dpEntrega, "Fecha de entrega estimada");
        double repuestos = Mensajes.leerDecimal(txtRepuestos.getText(), "Costo de repuestos: debe ser un número.");

        if (OrdenMantencion.TIPO.equals(tipo)) {
            int km = Mensajes.leerEntero(txtKilometraje.getText(), "Kilometraje: debe ser un número entero.");
            double tarifa = Mensajes.leerDecimal(txtTarifaFija.getText(), "Tarifa fija: debe ser un número.");
            return new OrdenMantencion(vehiculo, ingreso, entrega, txtDescripcion.getText(),
                    cbEstado.getValue(), repuestos, km, tarifa);
        }
        double horas = Mensajes.leerDecimal(txtHoras.getText(), "Horas de trabajo: debe ser un número.");
        double valorHora = Mensajes.leerDecimal(txtValorHora.getText(), "Valor hora: debe ser un número.");
        return new OrdenReparacion(vehiculo, ingreso, entrega, txtDescripcion.getText(),
                cbEstado.getValue(), repuestos, horas, valorHora);
    }

    /**
     * Lee la fecha escrita o elegida en el DatePicker.
     * Devuelve null si el campo está vacío y lanza un error si el texto no es una fecha válida.
     */
    private LocalDate leerFecha(DatePicker dp, String campo) {
        String texto = dp.getEditor().getText();
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return dp.getConverter().fromString(texto.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(campo + ": fecha inválida, usa el formato dd-mm-aaaa.");
        }
    }

    /** Fuerza el formato dd-MM-yyyy sin importar el idioma del sistema. */
    private void configurarFormatoFecha(DatePicker dp) {
        dp.setPromptText("dd-mm-aaaa");
        dp.setConverter(new StringConverter<>() {
            @Override
            public String toString(LocalDate fecha) {
                return fecha == null ? "" : fecha.format(Mensajes.FORMATO_FECHA);
            }

            @Override
            public LocalDate fromString(String texto) {
                return (texto == null || texto.isBlank()) ? null : LocalDate.parse(texto.trim(), Mensajes.FORMATO_FECHA);
            }
        });
    }

    private void actualizarCamposPorTipo() {
        boolean esMantencion = OrdenMantencion.TIPO.equals(cbTipo.getValue());
        panelMantencion.setVisible(esMantencion);
        panelMantencion.setManaged(esMantencion);
        panelReparacion.setVisible(!esMantencion);
        panelReparacion.setManaged(!esMantencion);
        actualizarTotal();
        if (lblTotal.getScene() != null) {
            lblTotal.getScene().getWindow().sizeToScene();
        }
    }

    /** Vista previa del total con la misma fórmula del modelo. */
    private void actualizarTotal() {
        try {
            double repuestos = Mensajes.leerDecimal(txtRepuestos.getText(), "");
            double total = OrdenMantencion.TIPO.equals(cbTipo.getValue())
                    ? Mensajes.leerDecimal(txtTarifaFija.getText(), "") + repuestos
                    : Mensajes.leerDecimal(txtHoras.getText(), "")
                      * Mensajes.leerDecimal(txtValorHora.getText(), "") + repuestos;
            lblTotal.setText("Total estimado: " + Mensajes.pesos(total));
        } catch (IllegalArgumentException e) {
            lblTotal.setText("Total estimado: —");
        }
    }

    private String sinDecimales(double valor) {
        return String.valueOf(Math.round(valor));
    }

    private void cerrar() {
        ((Stage) lblMensaje.getScene().getWindow()).close();
    }
}
