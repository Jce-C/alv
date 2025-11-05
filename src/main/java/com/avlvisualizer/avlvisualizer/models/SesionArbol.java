package com.avlvisualizer.avlvisualizer.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Clase SesionArbol: Guarda el "snapshot" de un árbol completo
 * para poder cambiar entre diferentes árboles.
 */
public class SesionArbol implements Serializable {

    private static final long serialVersionUID = 2L;

    // Atributos de la Sesión
    private String nombre;
    private String fecha;

    // Snapshot del árbol
    private EstadoArbol.NodoAVLSerializable raizGuardada;
    private List<String> operacionesGuardadas;

    // Constructor
    public SesionArbol(String nombre) {
        this.nombre = nombre;
        this.fecha = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());
        this.raizGuardada = null; // Empieza vacío
        this.operacionesGuardadas = new ArrayList<>();
        this.operacionesGuardadas.add("(Sesión nueva)");
    }

    // --- Getters y Setters ---

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getFecha() {
        return fecha;
    }

    // --- Métodos de guardado y carga ---

    /**
     * Guarda el estado actual del árbol en esta sesión
     */
    public void guardarEstado(ArbolAVL arbol) {
        // 1. Copia profunda de los nodos
        EstadoArbol snapshot = new EstadoArbol(arbol.raiz, "Guardado", "", 0);
        this.raizGuardada = snapshot.getRaizSerializada(); // Usamos el getter

        // 2. Copia del historial
        this.operacionesGuardadas = new ArrayList<>(arbol.obtenerOperaciones());

        // 3. Actualiza la fecha
        this.fecha = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());
    }

    /**
     * Restaura el árbol y el historial desde esta sesión
     */
    public void cargarEstado(ArbolAVL arbol) {
        // 1. Restaura los nodos
        EstadoArbol estado = new EstadoArbol(null, "", "", 0); // Constructor temporal
        arbol.raiz = estado.restaurarArbolRecursivo(this.raizGuardada);

        // 2. Restaura el historial
        arbol.setOperacionesRealizadas(this.operacionesGuardadas);
    }

    /**
     * Para que el ListView muestre el nombre y la fecha
     */
    @Override
    public String toString() {
        return this.nombre + "\n  (" + this.fecha + ")";
    }
}