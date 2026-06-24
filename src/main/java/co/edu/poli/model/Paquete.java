package co.edu.poli.model;

import com.google.cloud.firestore.annotation.Exclude;

/**
 * Representa un paquete almacenado en la coleccion paqueteria.
 */
public class Paquete {

    private String id;
    private String remitente;
    private String direccion_remitente;
    private String destinatario;
    private String direccion_destinatario;
    private String contenido;
    private int largo;
    private int ancho;
    private int alto;
    private int peso;
    private int peso_volumetrico;

    /**
     * Constructor vacio requerido por Firestore.
     */
    public Paquete() {
    }

    /**
     * Crea un paquete con todos sus datos de negocio.
     */
    public Paquete(String remitente, String direccion_remitente, String destinatario,
                   String direccion_destinatario, String contenido, int largo,
                   int ancho, int alto, int peso, int peso_volumetrico) {
        this.remitente = remitente;
        this.direccion_remitente = direccion_remitente;
        this.destinatario = destinatario;
        this.direccion_destinatario = direccion_destinatario;
        this.contenido = contenido;
        this.largo = largo;
        this.ancho = ancho;
        this.alto = alto;
        this.peso = peso;
        this.peso_volumetrico = peso_volumetrico;
    }

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    public String getRemitente() {
        return remitente;
    }

    public void setRemitente(String remitente) {
        this.remitente = remitente;
    }

    public String getDireccion_remitente() {
        return direccion_remitente;
    }

    public void setDireccion_remitente(String direccion_remitente) {
        this.direccion_remitente = direccion_remitente;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public String getDireccion_destinatario() {
        return direccion_destinatario;
    }

    public void setDireccion_destinatario(String direccion_destinatario) {
        this.direccion_destinatario = direccion_destinatario;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public int getLargo() {
        return largo;
    }

    public void setLargo(int largo) {
        this.largo = largo;
    }

    public int getAncho() {
        return ancho;
    }

    public void setAncho(int ancho) {
        this.ancho = ancho;
    }

    public int getAlto() {
        return alto;
    }

    public void setAlto(int alto) {
        this.alto = alto;
    }

    public int getPeso() {
        return peso;
    }

    public void setPeso(int peso) {
        this.peso = peso;
    }

    public int getPeso_volumetrico() {
        return peso_volumetrico;
    }

    public void setPeso_volumetrico(int peso_volumetrico) {
        this.peso_volumetrico = peso_volumetrico;
    }

    @Override
    public String toString() {
        return "Paquete{" +
                "id='" + id + '\'' +
                ", remitente='" + remitente + '\'' +
                ", direccion_remitente='" + direccion_remitente + '\'' +
                ", destinatario='" + destinatario + '\'' +
                ", direccion_destinatario='" + direccion_destinatario + '\'' +
                ", contenido='" + contenido + '\'' +
                ", largo=" + largo +
                ", ancho=" + ancho +
                ", alto=" + alto +
                ", peso=" + peso +
                ", peso_volumetrico=" + peso_volumetrico +
                '}';
    }
}
