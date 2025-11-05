package com.avlvisualizer.avlvisualizer.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase EstadoArbol: Guarda un "snapshot" del estado del árbol en un momento específico
 * Permite retroceder/avanzar en el historial sin recalcular todo
 *
 * Esto es importante para:
 * - Guardar el estado después de cada operación
 * - Poder mostrar animaciones paso a paso
 * - Permitir viajes en el tiempo (ir atrás/adelante)
 */
public class EstadoArbol implements Serializable {

    private static final long serialVersionUID = 1L;

    // El árbol en este momento específico
    private NodoAVLSerializable raiz;

    // Información sobre qué operación se realizó
    private String operacion;              // Ej: "Insertado 5", "Eliminado 3"
    private String detalleOperacion;       // Ej: "Rotación Derecha en nodo 10"
    private int numeroOperacion;           // 1, 2, 3, ... (orden cronológico)

    // Timestamp para debugging
    private long timestamp;

    // ============ CONSTRUCTOR ============

    public EstadoArbol(NodoAVL raizArbol, String operacion, String detalle, int numeroOp) {
        this.raiz = copiarArbol(raizArbol);
        this.operacion = operacion;
        this.detalleOperacion = detalle;
        this.numeroOperacion = numeroOp;
        this.timestamp = System.currentTimeMillis();
    }

    // ============ COPIAR ÁRBOL ============

    /**
     * Crea una copia profunda (deep copy) del árbol
     * Esto es CRUCIAL: necesitamos una copia completa, no referencias
     * Si no copiamos, todos los snapshots compartirían los mismos nodos
     */
    private NodoAVLSerializable copiarArbol(NodoAVL original) {
        if (original == null) {
            return null;
        }

        NodoAVLSerializable copia = new NodoAVLSerializable(original.valor);
        copia.altura = original.altura;
        copia.posX = original.posX;
        copia.posY = original.posY;
        copia.targetX = original.targetX;
        copia.targetY = original.targetY;
        copia.colorVisualizacion = original.colorVisualizacion;

        // Copiar recursivamente los hijos
        copia.izquierdo = copiarArbol(original.izquierdo);
        copia.derecho = copiarArbol(original.derecho);

        return copia;
    }

    // ============ RESTAURAR ÁRBOL ============

    /**
     * Convierte el árbol guardado de vuelta a NodoAVL (para restaurar estado)
     */
    public NodoAVL restaurarArbol() {
        return restaurarArbolRecursivo(this.raiz);
    }

    // --- INICIO DE LA CORRECCIÓN ---
    // 1. Se cambió de 'private' a 'public' para que SesionArbol pueda usarlo
    // 2. Se eliminó el método público duplicado

    /**
     * Helper público para restaurar (Necesario para SesionArbol)
     */
    public NodoAVL restaurarArbolRecursivo(NodoAVLSerializable serializable) {
        if (serializable == null) {
            return null;
        }

        NodoAVL nodo = new NodoAVL(serializable.valor);
        nodo.altura = serializable.altura;
        nodo.posX = serializable.posX;
        nodo.posY = serializable.posY;
        nodo.targetX = serializable.targetX;
        nodo.targetY = serializable.targetY;
        nodo.colorVisualizacion = serializable.colorVisualizacion;

        // (Esto ya no dará error, porque 'izquierdo' y 'derecho' son públicos
        // en la clase interna NodoAVLSerializable)
        nodo.izquierdo = restaurarArbolRecursivo(serializable.izquierdo);
        nodo.derecho = restaurarArbolRecursivo(serializable.derecho);

        return nodo;
    }
    // --- FIN DE LA CORRECCIÓN ---


    // ============ GETTERS ============

    public String getOperacion() {
        return operacion;
    }

    public String getDetalleOperacion() {
        return detalleOperacion;
    }

    public int getNumeroOperacion() {
        return numeroOperacion;
    }

    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Retorna la copia serializable de la raíz
     * (Necesario para la clase SesionArbol)
     */
    public NodoAVLSerializable getRaizSerializada() {
        return this.raiz;
    }

    public NodoAVL getRaiz() {
        return restaurarArbol();
    }

    /**
     * Retorna una descripción completa de este estado para mostrar en el historial
     */
    @Override
    public String toString() {
        return "#" + numeroOperacion + " - " + operacion +
                (detalleOperacion != null ? " (" + detalleOperacion + ")" : "");
    }

    // ============ CLASE INTERNA: NodoAVLSerializable ============

    /**
     * Versión serializable de NodoAVL
     * Necesitamos esto porque Serializable requiere que sea Serializable
     * (y así podemos guardar el árbol completo sin problemas)
     */
    public static class NodoAVLSerializable implements Serializable {
        private static final long serialVersionUID = 1L;

        public int valor;
        public NodoAVLSerializable izquierdo;
        public NodoAVLSerializable derecho;
        public int altura;
        public double posX, posY;
        public double targetX, targetY;
        public String colorVisualizacion;

        public NodoAVLSerializable(int valor) {
            this.valor = valor;
            this.altura = 1;
            this.posX = 0;
            this.posY = 0;
            this.targetX = 0;
            this.targetY = 0;
            this.colorVisualizacion = null;
        }
    }
}