package cl.duoc.taller.model;

/**
 * Comportamiento de todo lo que se le puede cobrar al cliente.
 */
public interface Cobrable {

    /** @return total a cobrar, en pesos. */
    double calcularTotal();
}
