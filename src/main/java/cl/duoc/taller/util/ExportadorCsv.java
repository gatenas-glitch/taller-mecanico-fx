package cl.duoc.taller.util;

import cl.duoc.taller.model.OrdenServicio;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exporta una lista de órdenes a un archivo CSV que se abre directamente en Excel.
 */
public final class ExportadorCsv {

    private static final String SEPARADOR = ";";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private ExportadorCsv() {
    }

    public static void exportar(List<OrdenServicio> ordenes, Path destino) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            out.write('﻿');
            out.write(String.join(SEPARADOR, "N°", "Patente", "Vehículo", "Propietario", "Tipo",
                    "Ingreso", "Entrega estimada", "Estado", "Descripción", "Total"));
            out.newLine();
            for (OrdenServicio o : ordenes) {
                out.write(String.join(SEPARADOR,
                        String.valueOf(o.getId()),
                        o.getVehiculo().getPatente(),
                        limpiar(o.getVehiculo().getMarca() + " " + o.getVehiculo().getModelo()),
                        limpiar(o.getVehiculo().getPropietario()),
                        o.getTipo(),
                        o.getFechaIngreso().format(FECHA),
                        o.getFechaEntregaEstimada() == null ? "" : o.getFechaEntregaEstimada().format(FECHA),
                        o.getEstado().toString(),
                        limpiar(o.getDescripcion()),
                        String.valueOf(Math.round(o.calcularTotal()))));
                out.newLine();
            }
        }
    }

    /** Encierra el texto entre comillas si trae separadores, comillas o saltos de línea. */
    private static String limpiar(String texto) {
        if (texto.contains(SEPARADOR) || texto.contains("\"") || texto.contains("\n")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
