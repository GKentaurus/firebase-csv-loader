package co.edu.poli.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.IOException;
import java.io.InputStream;

/**
 * Configura la conexion con Firebase Admin SDK.
 */
public final class FirebaseConfig {

    private static final String FIREBASE_KEY_FILE = "firebase-key.json";
    private static final String PROJECT_ID = "fundamentos-cloud-camc-aa04f";
    private static Firestore firestore;

    private FirebaseConfig() {
    }

    /**
     * Obtiene una instancia unica de Cloud Firestore.
     *
     * @return instancia configurada de Firestore
     */
    public static synchronized Firestore getFirestore() {
        if (firestore == null) {
            inicializarFirebase();
            firestore = FirestoreClient.getFirestore();
        }
        return firestore;
    }

    private static void inicializarFirebase() {
        if (!FirebaseApp.getApps().isEmpty()) {
            return;
        }

        try (InputStream serviceAccount = FirebaseConfig.class
                .getClassLoader()
                .getResourceAsStream(FIREBASE_KEY_FILE)) {

            if (serviceAccount == null) {
                throw new IllegalStateException("No se encontro src/main/resources/" + FIREBASE_KEY_FILE);
            }

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .setProjectId(PROJECT_ID)
                    .build();

            FirebaseApp.initializeApp(options);
        } catch (IOException e) {
            throw new IllegalStateException("No fue posible inicializar Firebase: " + e.getMessage(), e);
        }
    }
}
