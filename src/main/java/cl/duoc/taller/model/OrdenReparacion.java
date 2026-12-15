package cl.duoc.taller.model;

import java.time.LocalDate;

/**
 * Reparación cobrada por horas de trabajo.
 * <p>
 * Total = horas de trabajo × valor hora + costo de repuestos.
 */
public class OrdenReparacion extends OrdenServicio {

    public static final String TIPO = "Reparación";

    private double horasTrabajo;
    private double valorHora;

    public OrdenReparacion(Vehiculo vehiculo, LocalDate fechaIngreso, LocalDate fechaEntregaEstimada,
                           String descripcion, EstadoOrden estado, double costoRepuestos,
                           double horasTrabajo, double valorHora) {
        super(vehiculo, fechaIngreso, fechaEntregaEstimada, descripcion, estado, costoRepuestos);
        setHorasTrabajo(horasTrabajo);
        setValorHora(valorHora);
    }

    public double getHorasTrabajo() {
        return horasTrabajo;
    }

    public void setHorasTrabajo(double horasTrabajo) {
        if (horasTrabajo <= 0) {
            throw new IllegalArgumentException("Las horas de trabajo deben ser mayores que cero.");
        }
        this.horasTrabajo = horasTrabajo;
    }

    public double getValorHora() {
        return valorHora;
    }

    public void setValorHora(double valorHora) {
        validarNoNegativo(valorHora, "El valor hora");
        this.valorHora = valorHora;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTotal() {
        return horasTrabajo * valorHora + getCostoRepuestos();
    }
}
