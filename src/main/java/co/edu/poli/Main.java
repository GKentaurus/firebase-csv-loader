package co.edu.poli;

import co.edu.poli.config.FirebaseConfig;
import co.edu.poli.menu.Menu;
import co.edu.poli.service.FirestoreService;
import com.google.cloud.firestore.Firestore;

/**
 * Punto de entrada de la aplicacion de consola.
 */
public class Main {

    /**
     * Inicializa Firebase y ejecuta el menu principal.
     *
     * @param args argumentos de linea de comandos no utilizados
     */
    public static void main(String[] args) {
        Firestore firestore = FirebaseConfig.getFirestore();
        FirestoreService firestoreService = new FirestoreService(firestore);
        Menu menu = new Menu(firestoreService);
        menu.iniciar();
    }
}
