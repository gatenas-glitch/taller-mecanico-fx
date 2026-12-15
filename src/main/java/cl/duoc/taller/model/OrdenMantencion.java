package cl.duoc.taller.model;

import java.time.LocalDate;

/**
 * Mantención preventiva según kilometraje.
 * <p>
 * Total = tarifa fija de la mantención + costo de repuestos.
 */
public class OrdenMantencion extends OrdenServicio {

    public static final String TIPO = "Mantención";

    private int kilometraje;
    private double tarifaFija;

    public OrdenMantencion(Vehiculo vehiculo, LocalDate fechaIngreso, LocalDate fechaEntregaEstimada,
                           String descripcion, EstadoOrden estado, double costoRepuestos,
                           int kilometraje, double tarifaFija) {
        super(vehiculo, fechaIngreso, fechaEntregaEstimada, descripcion, estado, costoRepuestos);
        setKilometraje(kilometraje);
        setTarifaFija(tarifaFija);
    }

    public int getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(int kilometraje) {
        validarNoNegativo(kilometraje, "El kilometraje");
        this.kilometraje = kilometraje;
    }

    public double getTarifaFija() {
        return tarifaFija;
    }

    public void setTarifaFija(double tarifaFija) {
        validarNoNegativo(tarifaFija, "La tarifa fija");
        this.tarifaFija = tarifaFija;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTotal() {
        return tarifaFija + getCostoRepuestos();
    }
}
