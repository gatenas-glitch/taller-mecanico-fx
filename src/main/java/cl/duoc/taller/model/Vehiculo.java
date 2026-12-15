package cl.duoc.taller.model;

import java.time.Year;

/**
 * Vehículo que ingresa al taller, con los datos de contacto de su propietario.
 * <p>
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 */
public class Vehiculo {

    /** Formato antiguo AB1234 o nuevo BBBB12. */
    private static final String REGEX_PATENTE = "^([A-Z]{2}\\d{4}|[A-Z]{4}\\d{2})$";
    private static final int ANIO_MINIMO = 1950;

    private String patente;
    private String marca;
    private String modelo;
    private int anio;
    private String propietario;
    private String telefono;

    public Vehiculo(String patente, String marca, String modelo, int anio, String propietario, String telefono) {
        setPatente(patente);
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setPropietario(propietario);
        setTelefono(telefono);
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        if (patente == null || patente.isBlank()) {
            throw new IllegalArgumentException("La patente es obligatoria.");
        }
        String normalizada = patente.trim().toUpperCase().replace("-", "").replace(" ", "");
        if (!normalizada.matches(REGEX_PATENTE)) {
            throw new IllegalArgumentException("La patente debe tener el formato AB1234 o BBBB12.");
        }
        this.patente = normalizada;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = textoObligatorio(marca, "La marca");
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = textoObligatorio(modelo, "El modelo");
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        int maximo = Year.now().getValue() + 1;
        if (anio < ANIO_MINIMO || anio > maximo) {
            throw new IllegalArgumentException("El año debe estar entre " + ANIO_MINIMO + " y " + maximo + ".");
        }
        this.anio = anio;
    }

    public String getPropietario() {
        return propietario;
    }

    public void setPropietario(String propietario) {
        this.propietario = textoObligatorio(propietario, "El propietario");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos (ej: 912345678).");
        }
        this.telefono = telefono.trim();
    }

    private static String textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " es obligatorio.");
        }
        return valor.trim();
    }

    /** Texto que se muestra en los ComboBox. */
    @Override
    public String toString() {
        return patente + " - " + marca + " " + modelo;
    }
}
