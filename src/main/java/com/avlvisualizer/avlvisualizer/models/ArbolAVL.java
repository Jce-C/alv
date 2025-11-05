package com.avlvisualizer.avlvisualizer.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase ArbolAVL: Implementa la lógica completa de un árbol AVL
 * Maneja inserciones, eliminaciones, búsquedas y balanceo automático
 */
public class ArbolAVL {

    public NodoAVL raiz;
    private List<String> operacionesRealizadas;  // Para tracking de cambios

    // ============ CONSTRUCTOR ============

    public ArbolAVL() {
        this.raiz = null;
        this.operacionesRealizadas = new ArrayList<>();
    }

    // ============ INSERCIÓN ============

    /**
     * Inserta un valor en el árbol
     * @param valor El valor a insertar
     * @return true si se insertó, false si ya existía
     */
    public boolean insertar(int valor) {
        if (buscar(valor) != null) {
            operacionesRealizadas.add("Inserción fallida: " + valor + " ya existe");
            return false;
        }
        raiz = insertarRecursivo(raiz, valor);
        operacionesRealizadas.add("Insertado: " + valor);
        return true;
    }

    /**
     * Inserta múltiples valores de una sola vez
     * @param valores Array de valores a insertar
     * @return Lista de valores que se insertaron exitosamente
     */
    public List<Integer> insertarMultiples(int[] valores) {
        List<Integer> insertados = new ArrayList<>();
        for (int valor : valores) {
            if (insertar(valor)) {
                insertados.add(valor);
            }
        }
        return insertados;
    }

    private NodoAVL insertarRecursivo(NodoAVL nodo, int valor) {
        // Caso base: si es null, crear nuevo nodo
        if (nodo == null) {
            return new NodoAVL(valor);
        }

        // Insertar en el lado izquierdo si es menor
        if (valor < nodo.valor) {
            nodo.izquierdo = insertarRecursivo(nodo.izquierdo, valor);
        }
        // Insertar en el lado derecho si es mayor
        else if (valor > nodo.valor) {
            nodo.derecho = insertarRecursivo(nodo.derecho, valor);
        }
        // Si es igual, no insertar (no duplicados)
        else {
            return nodo;
        }

        // Actualizar altura
        nodo.actualizarAltura();

        // Obtener balance factor
        int balanceFactor = nodo.obtenerBalanceFactor();

        // ============ ROTACIONES ============

        // Caso Izquierda-Izquierda (LL)
        if (balanceFactor > 1 && valor < nodo.izquierdo.valor) {
            operacionesRealizadas.add("Rotación Derecha en nodo " + nodo.valor);
            return rotacionDerecha(nodo);
        }

        // Caso Derecha-Derecha (RR)
        if (balanceFactor < -1 && valor > nodo.derecho.valor) {
            operacionesRealizadas.add("Rotación Izquierda en nodo " + nodo.valor);
            return rotacionIzquierda(nodo);
        }

        // Caso Izquierda-Derecha (LR)
        if (balanceFactor > 1 && valor > nodo.izquierdo.valor) {
            operacionesRealizadas.add("Rotación Izquierda-Derecha en nodo " + nodo.valor);
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }

        // Caso Derecha-Izquierda (RL)
        if (balanceFactor < -1 && valor < nodo.derecho.valor) {
            operacionesRealizadas.add("Rotación Derecha-Izquierda en nodo " + nodo.valor);
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    // ============ ROTACIONES ============

    /**
     * Rotación a la derecha
     * y                x
     * / \              / \
     * x   C    --->    A   y
     * / \                  / \
     * A   B                B   C
     */
    // --- CORRECCIÓN AQUÍ ---
    protected NodoAVL rotacionDerecha(NodoAVL y) {
        NodoAVL x = y.izquierdo;
        NodoAVL B = x.derecho;

        x.derecho = y;
        y.izquierdo = B;

        y.actualizarAltura();
        x.actualizarAltura();

        return x;
    }

    /**
     * Rotación a la izquierda
     * x                  y
     * / \                / \
     * A   y     --->     x   C
     * / \            / \
     * B   C          A   B
     */
    // --- CORRECCIÓN AQUÍ ---
    protected NodoAVL rotacionIzquierda(NodoAVL x) {
        NodoAVL y = x.derecho;
        NodoAVL B = y.izquierdo;

        y.izquierdo = x;
        x.derecho = B;

        x.actualizarAltura();
        y.actualizarAltura();

        return y;
    }

    // ============ BÚSQUEDA ============

    /**
     * Busca un valor en el árbol
     * @param valor El valor a buscar
     * @return El nodo si existe, null si no
     */
    public NodoAVL buscar(int valor) {
        return buscarRecursivo(raiz, valor);
    }

    private NodoAVL buscarRecursivo(NodoAVL nodo, int valor) {
        if (nodo == null) {
            return null;
        }

        if (valor < nodo.valor) {
            return buscarRecursivo(nodo.izquierdo, valor);
        } else if (valor > nodo.valor) {
            return buscarRecursivo(nodo.derecho, valor);
        } else {
            return nodo;
        }
    }

    /**
     * Busca múltiples valores y retorna cuáles existen
     * @param valores Array de valores a buscar
     * @return Lista de valores que existen en el árbol
     */
    public List<Integer> buscarMultiples(int[] valores) {
        List<Integer> encontrados = new ArrayList<>();
        for (int valor : valores) {
            if (buscar(valor) != null) {
                encontrados.add(valor);
            }
        }
        operacionesRealizadas.add("Búsqueda de: " + java.util.Arrays.toString(valores));
        return encontrados;
    }

    // ============ ELIMINACIÓN ============

    /**
     * Elimina un valor del árbol
     * @param valor El valor a eliminar
     * @return true si se eliminó, false si no existía
     */
    public boolean eliminar(int valor) {
        if (buscar(valor) == null) {
            operacionesRealizadas.add("Eliminación fallida: " + valor + " no existe");
            return false;
        }
        raiz = eliminarRecursivo(raiz, valor);
        operacionesRealizadas.add("Eliminado: " + valor);
        return true;
    }

    /**
     * Elimina múltiples valores
     * Si uno no existe, retorna false y no elimina ninguno
     * @param valores Array de valores a eliminar
     * @return true si todos se eliminaron, false si alguno no existe
     */
    public boolean eliminarMultiples(int[] valores) {
        // Verificar que TODOS existan antes de eliminar
        for (int valor : valores) {
            if (buscar(valor) == null) {
                operacionesRealizadas.add("Eliminación múltiple fallida: " + valor + " no existe");
                return false;
            }
        }

        // Si todos existen, eliminar todos
        for (int valor : valores) {
            eliminar(valor);
        }
        return true;
    }

    private NodoAVL eliminarRecursivo(NodoAVL nodo, int valor) {
        if (nodo == null) {
            return null;
        }

        if (valor < nodo.valor) {
            nodo.izquierdo = eliminarRecursivo(nodo.izquierdo, valor);
        } else if (valor > nodo.valor) {
            nodo.derecho = eliminarRecursivo(nodo.derecho, valor);
        } else {
            // Nodo a eliminar encontrado

            // Caso 1: Sin hijos (hoja)
            if (nodo.izquierdo == null && nodo.derecho == null) {
                return null;
            }

            // Caso 2: Un hijo
            if (nodo.izquierdo == null) {
                return nodo.derecho;
            }
            if (nodo.derecho == null) {
                return nodo.izquierdo;
            }

            // Caso 3: Dos hijos
            // Buscar el sucesor inorden (mínimo del subárbol derecho)
            NodoAVL minDerecha = encontrarMinimo(nodo.derecho);
            nodo.valor = minDerecha.valor;
            nodo.derecho = eliminarRecursivo(nodo.derecho, minDerecha.valor);
        }

        // Actualizar altura y balancear
        if (nodo != null) {
            nodo.actualizarAltura();

            int balanceFactor = nodo.obtenerBalanceFactor();

            // Rotación Derecha (LL)
            if (balanceFactor > 1 && nodo.izquierdo.obtenerBalanceFactor() >= 0) {
                return rotacionDerecha(nodo);
            }

            // Rotación Izquierda (RR)
            if (balanceFactor < -1 && nodo.derecho.obtenerBalanceFactor() <= 0) {
                return rotacionIzquierda(nodo);
            }

            // Rotación Izquierda-Derecha (LR)
            if (balanceFactor > 1 && nodo.izquierdo.obtenerBalanceFactor() < 0) {
                nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
                return rotacionDerecha(nodo);
            }

            // Rotación Derecha-Izquierda (RL)
            if (balanceFactor < -1 && nodo.derecho.obtenerBalanceFactor() > 0) {
                nodo.derecho = rotacionDerecha(nodo.derecho);
                return rotacionIzquierda(nodo);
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

    // ============ UTILIDADES ============

    /**
     * Obtiene todos los nodos en orden (inorden)
     */
    public List<NodoAVL> obtenerEnOrden() {
        List<NodoAVL> resultado = new ArrayList<>();
        inorden(raiz, resultado);
        return resultado;
    }

    private void inorden(NodoAVL nodo, List<NodoAVL> resultado) {
        if (nodo != null) {
            inorden(nodo.izquierdo, resultado);
            resultado.add(nodo);
            inorden(nodo.derecho, resultado);
        }
    }

    /**
     * Obtiene todos los nodos (para recorrer la estructura completa)
     */
    public List<NodoAVL> obtenerTodosNodos() {
        List<NodoAVL> resultado = new ArrayList<>();
        obtenerTodosNodosRecursivo(raiz, resultado);
        return resultado;
    }

    private void obtenerTodosNodosRecursivo(NodoAVL nodo, List<NodoAVL> resultado) {
        if (nodo != null) {
            resultado.add(nodo);
            obtenerTodosNodosRecursivo(nodo.izquierdo, resultado);
            obtenerTodosNodosRecursivo(nodo.derecho, resultado);
        }
    }

    /**
     * Limpia el árbol
     */
    public void limpiar() {
        raiz = null;
        operacionesRealizadas.add("Árbol limpiado");
    }

    /**
     * Retorna el historial de operaciones
     */
    public List<String> obtenerOperaciones() {
        return operacionesRealizadas;
    }
    public void setOperacionesRealizadas(List<String> operaciones) {
        this.operacionesRealizadas = new ArrayList<>(operaciones);
    }
    /**
     * Retorna verdadero si el árbol está vacío
     */
    public boolean estaVacio() {
        return raiz == null;
    }
}