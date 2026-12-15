package cl.duoc.taller.model;

import java.time.LocalDate;

/**
 * Datos comunes de toda orden de servicio del taller.
 * <p>
 * El identificador (id) vale 0 mientras la orden no ha sido almacenada.
 */
public abstract class OrdenServicio implements Cobrable {

    private int id;
    private Vehiculo vehiculo;
    private LocalDate fechaIngreso;
    private LocalDate fechaEntregaEstimada;
    private String descripcion;
    private EstadoOrden estado;
    private double costoRepuestos;

    protected OrdenServicio(Vehiculo vehiculo, LocalDate fechaIngreso, LocalDate fechaEntregaEstimada,
                            String descripcion, EstadoOrden estado, double costoRepuestos) {
        setVehiculo(vehiculo);
        setFechas(fechaIngreso, fechaEntregaEstimada);
        setDescripcion(descripcion);
        setEstado(estado);
        setCostoRepuestos(costoRepuestos);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("Selecciona el vehículo de la orden.");
        }
        this.vehiculo = vehiculo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public LocalDate getFechaEntregaEstimada() {
        return fechaEntregaEstimada;
    }

    /**
     * Asigna ambas fechas juntas para poder validar que la entrega no sea
     * anterior al ingreso. La fecha de entrega estimada es opcional.
     */
    public void setFechas(LocalDate fechaIngreso, LocalDate fechaEntregaEstimada) {
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("La fecha de ingreso es obligatoria.");
        }
        if (fechaEntregaEstimada != null && fechaEntregaEstimada.isBefore(fechaIngreso)) {
            throw new IllegalArgumentException("La fecha de entrega no puede ser anterior a la de ingreso.");
        }
        this.fechaIngreso = fechaIngreso;
        this.fechaEntregaEstimada = fechaEntregaEstimada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del trabajo es obligatoria.");
        }
        if (descripcion.trim().length() > 255) {
            throw new IllegalArgumentException("La descripción no puede superar 255 caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona el estado de la orden.");
        }
        this.estado = estado;
    }

    public double getCostoRepuestos() {
        return costoRepuestos;
    }

    public void setCostoRepuestos(double costoRepuestos) {
        validarNoNegativo(costoRepuestos, "El costo de repuestos");
        this.costoRepuestos = costoRepuestos;
    }

    /** Una orden entregada al cliente queda cerrada y ya no se modifica. */
    public boolean isEditable() {
        return estado != EstadoOrden.ENTREGADA;
    }

    /** @return tipo de la orden: "Mantención" o "Reparación". */
    public abstract String getTipo();

    protected static void validarNoNegativo(double valor, String campo) {
        if (valor < 0) {
            throw new IllegalArgumentException(campo + " no puede ser negativo.");
        }
    }
}
