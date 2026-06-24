package co.edu.poli.service;

import co.edu.poli.model.Paquete;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * Encapsula las operaciones contra Cloud Firestore.
 */
public class FirestoreService {

    private static final String COLLECTION_NAME = "paqueteria";
    private final CollectionReference paqueteriaCollection;

    /**
     * Crea el servicio usando una instancia de Firestore ya configurada.
     *
     * @param firestore conexion de Firestore
     */
    public FirestoreService(Firestore firestore) {
        this.paqueteriaCollection = firestore.collection(COLLECTION_NAME);
    }

    /**
     * Guarda un paquete y retorna el ID generado por Firestore.
     *
     * @param paquete paquete a guardar
     * @return ID generado
     */
    public String guardarPaquete(Paquete paquete) {
        DocumentReference documentReference = paqueteriaCollection.document();
        esperar(documentReference.set(paquete));
        return documentReference.getId();
    }

    /**
     * Obtiene todos los paquetes registrados.
     *
     * @return lista de paquetes
     */
    public List<Paquete> obtenerTodos() {
        QuerySnapshot querySnapshot = esperar(paqueteriaCollection.get());
        List<Paquete> paquetes = new ArrayList<>();

        for (QueryDocumentSnapshot document : querySnapshot.getDocuments()) {
            Paquete paquete = document.toObject(Paquete.class);
            paquete.setId(document.getId());
            paquetes.add(paquete);
        }

        return paquetes;
    }

    /**
     * Busca un paquete por ID de documento.
     *
     * @param id ID del documento
     * @return paquete encontrado o null si no existe
     */
    public Paquete buscarPorId(String id) {
        DocumentSnapshot documentSnapshot = esperar(paqueteriaCollection.document(id).get());

        if (!documentSnapshot.exists()) {
            return null;
        }

        Paquete paquete = documentSnapshot.toObject(Paquete.class);
        if (paquete != null) {
            paquete.setId(documentSnapshot.getId());
        }
        return paquete;
    }

    /**
     * Busca paquetes cuyo destinatario coincida exactamente con el valor indicado.
     *
     * @param destinatario nombre del destinatario
     * @return lista de coincidencias
     */
    public List<Paquete> buscarPorDestinatario(String destinatario) {
        QuerySnapshot querySnapshot = esperar(
                paqueteriaCollection.whereEqualTo("destinatario", destinatario).get()
        );
        List<Paquete> paquetes = new ArrayList<>();

        for (QueryDocumentSnapshot document : querySnapshot.getDocuments()) {
            Paquete paquete = document.toObject(Paquete.class);
            paquete.setId(document.getId());
            paquetes.add(paquete);
        }

        return paquetes;
    }

    /**
     * Actualiza campos puntuales de un documento existente.
     *
     * @param id ID del documento
     * @param campos campos a modificar
     */
    public void actualizarPaquete(String id, Map<String, Object> campos) {
        Paquete paqueteExistente = buscarPorId(id);
        if (paqueteExistente == null) {
            throw new IllegalArgumentException("No existe un documento con ID: " + id);
        }
        esperar(paqueteriaCollection.document(id).update(campos));
    }

    /**
     * Elimina un documento por ID.
     *
     * @param id ID del documento
     */
    public void eliminarPaquete(String id) {
        Paquete paqueteExistente = buscarPorId(id);
        if (paqueteExistente == null) {
            throw new IllegalArgumentException("No existe un documento con ID: " + id);
        }
        esperar(paqueteriaCollection.document(id).delete());
    }

    private <T> T esperar(ApiFuture<T> future) {
        try {
            return future.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("La operacion con Firestore fue interrumpida.", e);
        } catch (ExecutionException e) {
            String mensaje = e.getCause() == null ? e.getMessage() : e.getCause().getMessage();
            throw new IllegalStateException("Error ejecutando operacion en Firestore: " + mensaje, e.getCause());
        }
    }
}
