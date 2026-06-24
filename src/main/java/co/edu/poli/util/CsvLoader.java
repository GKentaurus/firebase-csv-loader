package co.edu.poli.util;

import co.edu.poli.model.Paquete;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Carga paquetes desde archivos CSV.
 */
public class CsvLoader {

    private static final int EXPECTED_COLUMNS = 10;

    /**
     * Lee un archivo CSV y convierte sus filas validas en paquetes.
     *
     * @param ruta ruta del archivo CSV
     * @return lista de paquetes validos
     * @throws IOException si no se puede leer el archivo
     * @throws CsvValidationException si OpenCSV detecta un problema de formato
     */
    public List<Paquete> cargarDesdeCsv(String ruta) throws IOException, CsvValidationException {
        List<Paquete> paquetes = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(ruta, StandardCharsets.UTF_8))) {
            String[] header = reader.readNext();
            validarEncabezado(header);

            String[] fila;
            int numeroFila = 1;
            while ((fila = reader.readNext()) != null) {
                numeroFila++;
                if (esFilaVacia(fila)) {
                    continue;
                }

                try {
                    validarCantidadColumnas(fila, numeroFila);
                    paquetes.add(crearPaquete(fila));
                } catch (IllegalArgumentException e) {
                    System.out.println("Fila " + numeroFila + " ignorada: " + e.getMessage());
                }
            }
        }

        return paquetes;
    }

    private void validarEncabezado(String[] header) {
        if (header == null) {
            throw new IllegalArgumentException("El archivo CSV esta vacio.");
        }
        validarCantidadColumnas(header, 1);
    }

    private void validarCantidadColumnas(String[] fila, int numeroFila) {
        if (fila.length < EXPECTED_COLUMNS) {
            throw new IllegalArgumentException("columnas faltantes. Se esperaban "
                    + EXPECTED_COLUMNS + " columnas y se encontraron " + fila.length
                    + " en la fila " + numeroFila + ".");
        }
    }

    private boolean esFilaVacia(String[] fila) {
        for (String valor : fila) {
            if (valor != null && !valor.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private Paquete crearPaquete(String[] fila) {
        return new Paquete(
                validarTexto(fila[0], "remitente"),
                validarTexto(fila[1], "direccion_remitente"),
                validarTexto(fila[2], "destinatario"),
                validarTexto(fila[3], "direccion_destinatario"),
                validarTexto(fila[4], "contenido"),
                parsearEntero(fila[5], "largo"),
                parsearEntero(fila[6], "ancho"),
                parsearEntero(fila[7], "alto"),
                parsearEntero(fila[8], "peso"),
                parsearEntero(fila[9], "peso_volumetrico")
        );
    }

    private String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("el campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    private int parsearEntero(String valor, String campo) {
        try {
            return Integer.parseInt(validarTexto(valor, campo));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("el campo " + campo + " debe ser numerico.");
        }
    }
}
