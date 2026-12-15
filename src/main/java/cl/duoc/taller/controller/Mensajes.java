package cl.duoc.taller.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

/**
 * Utilidades de la vista compartidas por los controladores: área de mensajes,
 * confirmaciones y formato de montos y fechas.
 */
final class Mensajes {

    static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private Mensajes() {
    }

    static void exito(Label lbl, String mensaje) {
        mostrar(lbl, mensaje, "mensaje-exito");
    }

    static void info(Label lbl, String mensaje) {
        mostrar(lbl, mensaje, "mensaje-info");
    }

    static void error(Label lbl, String mensaje) {
        mostrar(lbl, mensaje, "mensaje-error");
    }

    private static void mostrar(Label lbl, String mensaje, String clase) {
        lbl.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lbl.getStyleClass().add(clase);
        lbl.setText(mensaje);
    }

    static boolean confirmar(String titulo, String pregunta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, pregunta, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    static String pesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    static int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    static double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }
}
