package cl.duoc.taller.model;

/**
 * Estados por los que pasa una orden de servicio.
 */
public enum EstadoOrden {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    TERMINADA("Terminada"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * @return el estado que sigue en el flujo del taller.
     * @throws IllegalStateException si la orden ya fue entregada (estado final).
     */
    public EstadoOrden siguiente() {
        if (this == ENTREGADA) {
            throw new IllegalStateException("La orden ya fue entregada; no hay un estado siguiente.");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
