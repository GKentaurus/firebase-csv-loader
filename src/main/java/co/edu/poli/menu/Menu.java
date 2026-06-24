package co.edu.poli.menu;

import co.edu.poli.model.Paquete;
import co.edu.poli.service.FirestoreService;
import co.edu.poli.util.CsvLoader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Gestiona exclusivamente la interaccion por consola con el usuario.
 */
public class Menu {

    private static final String DEFAULT_CSV_PATH = "src/main/resources/paqueteria.csv";
    private final FirestoreService firestoreService;
    private final CsvLoader csvLoader;
    private final Scanner scanner;

    /**
     * Crea el menu principal.
     *
     * @param firestoreService servicio de Firestore
     */
    public Menu(FirestoreService firestoreService) {
        this.firestoreService = firestoreService;
        this.csvLoader = new CsvLoader();
        this.scanner = new Scanner(System.in);
    }

    /**
     * Ejecuta el ciclo del menu hasta que el usuario seleccione salir.
     */
    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opcion: ");
            ejecutarOpcion(opcion);
        } while (opcion != 7);
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("=================================");
        System.out.println("SISTEMA DE PAQUETERIA FIREBASE");
        System.out.println("=================================");
        System.out.println("1. Importar CSV");
        System.out.println("2. Listar registros");
        System.out.println("3. Buscar por ID");
        System.out.println("4. Buscar por destinatario");
        System.out.println("5. Actualizar registro");
        System.out.println("6. Eliminar registro");
        System.out.println("7. Salir");
    }

    private void ejecutarOpcion(int opcion) {
        try {
            switch (opcion) {
                case 1 -> importarCsv();
                case 2 -> listarRegistros();
                case 3 -> buscarPorId();
                case 4 -> buscarPorDestinatario();
                case 5 -> actualizarRegistro();
                case 6 -> eliminarRegistro();
                case 7 -> System.out.println("Saliendo del sistema...");
                default -> System.out.println("Opcion invalida. Intente nuevamente.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void importarCsv() {
        String ruta = leerTexto("Ruta del CSV [" + DEFAULT_CSV_PATH + "]: ");
        if (ruta.isBlank()) {
            ruta = DEFAULT_CSV_PATH;
        }

        try {
            List<Paquete> paquetes = csvLoader.cargarDesdeCsv(ruta);

            if (paquetes.isEmpty()) {
                System.out.println("No se encontraron filas validas para importar.");
                return;
            }

            for (Paquete paquete : paquetes) {
                String idGenerado = firestoreService.guardarPaquete(paquete);
                System.out.println("Paquete guardado con ID: " + idGenerado);
            }

            System.out.println("Importacion finalizada. Total importado: " + paquetes.size());
        } catch (IOException e) {
            System.out.println("No fue posible leer el archivo CSV: " + e.getMessage());
        } catch (CsvValidationException e) {
            System.out.println("El CSV tiene un formato invalido: " + e.getMessage());
        }
    }

    private void listarRegistros() {
        List<Paquete> paquetes = firestoreService.obtenerTodos();

        if (paquetes.isEmpty()) {
            System.out.println("No hay registros en la coleccion paqueteria.");
            return;
        }

        for (Paquete paquete : paquetes) {
            mostrarResumen(paquete);
        }
    }

    private void buscarPorId() {
        String id = leerTexto("Ingrese ID: ");
        Paquete paquete = firestoreService.buscarPorId(id);

        if (paquete == null) {
            System.out.println("No existe un registro con ID: " + id);
            return;
        }

        mostrarDetalle(paquete);
    }

    private void buscarPorDestinatario() {
        String destinatario = leerTexto("Ingrese destinatario: ");
        List<Paquete> paquetes = firestoreService.buscarPorDestinatario(destinatario);

        if (paquetes.isEmpty()) {
            System.out.println("No se encontraron registros para el destinatario: " + destinatario);
            return;
        }

        for (Paquete paquete : paquetes) {
            mostrarDetalle(paquete);
        }
    }

    private void actualizarRegistro() {
        String id = leerTexto("ID del documento: ");
        Map<String, Object> campos = new HashMap<>();

        agregarTextoSiNoEstaVacio(campos, "remitente", "Nuevo remitente (Enter para conservar): ");
        agregarTextoSiNoEstaVacio(campos, "destinatario", "Nuevo destinatario (Enter para conservar): ");
        agregarTextoSiNoEstaVacio(campos, "contenido", "Nuevo contenido (Enter para conservar): ");

        String peso = leerTexto("Nuevo peso (Enter para conservar): ");
        if (!peso.isBlank()) {
            campos.put("peso", convertirPeso(peso));
        }

        if (campos.isEmpty()) {
            System.out.println("No se ingresaron cambios.");
            return;
        }

        firestoreService.actualizarPaquete(id, campos);
        System.out.println("Registro actualizado correctamente.");
    }

    private void eliminarRegistro() {
        String id = leerTexto("ID del documento: ");
        firestoreService.eliminarPaquete(id);
        System.out.println("Registro eliminado correctamente.");
    }

    private void agregarTextoSiNoEstaVacio(Map<String, Object> campos, String campo, String mensaje) {
        String valor = leerTexto(mensaje);
        if (!valor.isBlank()) {
            campos.put(campo, valor);
        }
    }

    private int convertirPeso(String peso) {
        try {
            return Integer.parseInt(peso.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El peso debe ser numerico.");
        }
    }

    private int leerEntero(String mensaje) {
        while (true) {
            String valor = leerTexto(mensaje);
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("Debe ingresar un numero valido.");
            }
        }
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private void mostrarResumen(Paquete paquete) {
        System.out.println("---------------------------------");
        System.out.println("ID: " + paquete.getId());
        System.out.println("Remitente: " + paquete.getRemitente());
        System.out.println("Destinatario: " + paquete.getDestinatario());
        System.out.println("Contenido: " + paquete.getContenido());
        System.out.println("Peso: " + paquete.getPeso());
    }

    private void mostrarDetalle(Paquete paquete) {
        System.out.println("---------------------------------");
        System.out.println("ID: " + paquete.getId());
        System.out.println("Remitente: " + paquete.getRemitente());
        System.out.println("Direccion remitente: " + paquete.getDireccion_remitente());
        System.out.println("Destinatario: " + paquete.getDestinatario());
        System.out.println("Direccion destinatario: " + paquete.getDireccion_destinatario());
        System.out.println("Contenido: " + paquete.getContenido());
        System.out.println("Largo: " + paquete.getLargo());
        System.out.println("Ancho: " + paquete.getAncho());
        System.out.println("Alto: " + paquete.getAlto());
        System.out.println("Peso: " + paquete.getPeso());
        System.out.println("Peso volumetrico: " + paquete.getPeso_volumetrico());
    }
}
