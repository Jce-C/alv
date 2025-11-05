package com.avlvisualizer.avlvisualizer.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Extensión de ArbolAVL que captura cada paso de la operación para animación
 */
public class ArbolAVLAnimado extends ArbolAVL {

    public static class PasoOperacion {
        public enum Tipo {
            COMPARACION,    // Nodo visitado en búsqueda
            INSERCION,      // Nodo insertado
            ACTUALIZACION,  // Altura actualizada
            ROTACION,       // Rotación efectuada
            BALANCEO        // Rebalanceo completado
        }

        public final Tipo tipo;
        public final int nodoValor;
        public final int nodoDestino;  // Para comparaciones
        public final String direccion; // "izq" o "der"
        public final String descripcion;
        public final int balanceFactor;
        public final int altura;

        public PasoOperacion(Tipo tipo, int nodo, String desc) {
            this(tipo, nodo, -1, null, desc, 0, 0);
        }

        public PasoOperacion(Tipo tipo, int nodo, int destino, String dir,
                             String desc, int bf, int alt) {
            this.tipo = tipo;
            this.nodoValor = nodo;
            this.nodoDestino = destino;
            this.direccion = dir;
            this.descripcion = desc;
            this.balanceFactor = bf;
            this.altura = alt;
        }
    }

    public static class OperacionAnimada {
        public final String operacion;  // "Insertar 5", "Eliminar 10"
        public final List<PasoOperacion> pasos;
        public final NodoAVL arbolAntes;
        // --- CORRECCIÓN AQUÍ ---
        public NodoAVL arbolDespues; // Se quitó 'final'
        public final long timestamp;

        public OperacionAnimada(String op, NodoAVL antes, NodoAVL despues) {
            this.operacion = op;
            this.pasos = new ArrayList<>();
            this.arbolAntes = copiarArbol(antes);
            this.arbolDespues = copiarArbol(despues); // Se asigna aquí
            this.timestamp = System.currentTimeMillis();
        }

        private static NodoAVL copiarArbol(NodoAVL nodo) {
            if (nodo == null) return null;
            NodoAVL copia = new NodoAVL(nodo.valor);
            copia.altura = nodo.altura;
            copia.izquierdo = copiarArbol(nodo.izquierdo);
            copia.derecho = copiarArbol(nodo.derecho);
            return copia;
        }
    }

    private List<OperacionAnimada> operacionesAnimadas;
    private OperacionAnimada operacionActual;

    public ArbolAVLAnimado() {
        super();
        this.operacionesAnimadas = new ArrayList<>();
    }

    /**
     * Inserta valor capturando cada paso
     */
    public boolean insertarConAnimacion(int valor) {
        if (buscar(valor) != null) {
            return false;
        }

        NodoAVL arbolAntes = copiarArbol(raiz);

        operacionActual = new OperacionAnimada("Insertar " + valor, raiz, null);

        raiz = insertarRecursivoAnimado(raiz, valor, null, false);

        operacionActual.arbolDespues = copiarArbol(raiz); // Y se re-asigna aquí
        operacionesAnimadas.add(operacionActual);

        return true;
    }

    private NodoAVL insertarRecursivoAnimado(NodoAVL nodo, int valor,
                                             NodoAVL padre, boolean esIzquierda) {
        if (nodo == null) {
            // PASO: Inserción del nodo
            operacionActual.pasos.add(
                    new PasoOperacion(PasoOperacion.Tipo.INSERCION, valor,
                            "Nuevo nodo insertado: " + valor)
            );
            return new NodoAVL(valor);
        }

        // PASO: Comparación
        operacionActual.pasos.add(
                new PasoOperacion(PasoOperacion.Tipo.COMPARACION, nodo.valor, valor,
                        valor < nodo.valor ? "izq" : "der",
                        "Comparando " + valor + " con " + nodo.valor,
                        nodo.obtenerBalanceFactor(),
                        nodo.altura)
        );

        if (valor < nodo.valor) {
            nodo.izquierdo = insertarRecursivoAnimado(nodo.izquierdo, valor, nodo, true);
        } else if (valor > nodo.valor) {
            nodo.derecho = insertarRecursivoAnimado(nodo.derecho, valor, nodo, false);
        } else {
            return nodo;
        }

        // PASO: Actualización de altura
        nodo.actualizarAltura();
        operacionActual.pasos.add(
                new PasoOperacion(PasoOperacion.Tipo.ACTUALIZACION, nodo.valor,
                        "Altura actualizada a " + nodo.altura)
        );

        int balanceFactor = nodo.obtenerBalanceFactor();

        // Rotaciones
        if (balanceFactor > 1 && valor < nodo.izquierdo.valor) {
            operacionActual.pasos.add(
                    new PasoOperacion(PasoOperacion.Tipo.ROTACION, nodo.valor,
                            "Rotación Derecha en nodo " + nodo.valor)
            );
            return rotacionDerecha(nodo);
        }

        if (balanceFactor < -1 && valor > nodo.derecho.valor) {
            operacionActual.pasos.add(
                    new PasoOperacion(PasoOperacion.Tipo.ROTACION, nodo.valor,
                            "Rotación Izquierda en nodo " + nodo.valor)
            );
            return rotacionIzquierda(nodo);
        }

        if (balanceFactor > 1 && valor > nodo.izquierdo.valor) {
            operacionActual.pasos.add(
                    new PasoOperacion(PasoOperacion.Tipo.ROTACION, nodo.valor,
                            "Rotación Izquierda-Derecha en nodo " + nodo.valor)
            );
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }

        if (balanceFactor < -1 && valor < nodo.derecho.valor) {
            operacionActual.pasos.add(
                    new PasoOperacion(PasoOperacion.Tipo.ROTACION, nodo.valor,
                            "Rotación Derecha-Izquierda en nodo " + nodo.valor)
            );
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    /**
     * Elimina valor capturando cada paso
     */
    public boolean eliminarConAnimacion(int valor) {
        if (buscar(valor) == null) {
            return false;
        }

        operacionActual = new OperacionAnimada("Eliminar " + valor, raiz, null);

        raiz = eliminarRecursivoAnimado(raiz, valor);

        operacionActual.arbolDespues = copiarArbol(raiz);
        operacionesAnimadas.add(operacionActual);

        return true;
    }

    private NodoAVL eliminarRecursivoAnimado(NodoAVL nodo, int valor) {
        if (nodo == null) {
            return null;
        }

        operacionActual.pasos.add(
                new PasoOperacion(PasoOperacion.Tipo.COMPARACION, nodo.valor, valor,
                        valor < nodo.valor ? "izq" : "der",
                        "Buscando " + valor + " en nodo " + nodo.valor,
                        nodo.obtenerBalanceFactor(),
                        nodo.altura)
        );

        if (valor < nodo.valor) {
            nodo.izquierdo = eliminarRecursivoAnimado(nodo.izquierdo, valor);
        } else if (valor > nodo.valor) {
            nodo.derecho = eliminarRecursivoAnimado(nodo.derecho, valor);
        } else {
            // Nodo encontrado
            operacionActual.pasos.add(
                    new PasoOperacion(PasoOperacion.Tipo.INSERCION, nodo.valor,
                            "Nodo " + valor + " encontrado para eliminar")
            );

            if (nodo.izquierdo == null) return nodo.derecho;
            if (nodo.derecho == null) return nodo.izquierdo;

            NodoAVL minDerecha = encontrarMinimo(nodo.derecho);
            nodo.valor = minDerecha.valor;
            nodo.derecho = eliminarRecursivoAnimado(nodo.derecho, minDerecha.valor);
        }

        if (nodo != null) {
            nodo.actualizarAltura();
            operacionActual.pasos.add(
                    new PasoOperacion(PasoOperacion.Tipo.ACTUALIZACION, nodo.valor,
                            "Altura actualizada a " + nodo.altura)
            );

            int balanceFactor = nodo.obtenerBalanceFactor();

            if (Math.abs(balanceFactor) > 1) {
                if (balanceFactor > 1 && nodo.izquierdo.obtenerBalanceFactor() >= 0) {
                    operacionActual.pasos.add(
                            new PasoOperacion(PasoOperacion.Tipo.ROTACION, nodo.valor,
                                    "Rotación Derecha en nodo " + nodo.valor)
                    );
                    return rotacionDerecha(nodo);
                }
                // ... otras rotaciones similares
            }
        }

        return nodo;
    }

    private NodoAVL encontrarMinimo(NodoAVL nodo) {
        while (nodo.izquierdo != null) {
            nodo = nodo.izquierdo;
        }
        return nodo;
    }

    private static NodoAVL copiarArbol(NodoAVL nodo) {
        if (nodo == null) return null;
        NodoAVL copia = new NodoAVL(nodo.valor);
        copia.altura = nodo.altura;
        copia.izquierdo = copiarArbol(nodo.izquierdo);
        copia.derecho = copiarArbol(nodo.derecho);
        return copia;
    }

    public List<OperacionAnimada> obtenerOperacionesAnimadas() {
        return operacionesAnimadas;
    }

    public void limpiarOperacionesAnimadas() {
        operacionesAnimadas.clear();
    }
}