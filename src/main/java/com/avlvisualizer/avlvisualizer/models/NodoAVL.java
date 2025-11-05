package com.avlvisualizer.avlvisualizer.models;

/**
 * Clase NodoAVL: Representa un nodo individual del árbol AVL
 * Cada nodo almacena un valor, referencias a sus hijos y la altura
 */
public class NodoAVL {

    // ============ ATRIBUTOS ============

    public int valor;                  // El valor/dato del nodo
    public NodoAVL izquierdo;          // Referencia al hijo izquierdo
    public NodoAVL derecho;            // Referencia al hijo derecho
    public int altura;                 // Altura del nodo (para balanceo)

    // ATRIBUTOS PARA LA VISUALIZACIÓN
    public double posX;                // Posición X en el canvas
    public double posY;                // Posición Y en el canvas
    public double targetX;             // Posición X destino (para animaciones)
    public double targetY;             // Posición Y destino (para animaciones)
    public String colorVisualizacion;  // Color para búsquedas múltiples

    // ============ CONSTRUCTOR ============

    /**
     * Constructor: Crea un nodo con un valor específico
     * @param valor El valor del nodo
     */
    public NodoAVL(int valor) {
        this.valor = valor;
        this.izquierdo = null;
        this.derecho = null;
        this.altura = 1;              // Los nodos nuevos tienen altura 1

        // Inicializar posiciones
        this.posX = 0;
        this.posY = 0;
        this.targetX = 0;
        this.targetY = 0;

        // Sin color específico inicialmente
        this.colorVisualizacion = null;
    }

    // ============ MÉTODOS ÚTILES ============

    /**
     * Obtiene la altura del nodo (si es null, retorna 0)
     * Útil para calcular el balance factor
     */
    public static int obtenerAltura(NodoAVL nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    /**
     * Calcula el factor de balance del nodo
     * Para un árbol AVL balanceado, esto debe estar entre -1 y 1
     * balance = altura(izq) - altura(der)
     */
    public int obtenerBalanceFactor() {
        return obtenerAltura(this.izquierdo) - obtenerAltura(this.derecho);
    }

    /**
     * Actualiza la altura del nodo basándose en sus hijos
     * Se llama después de inserciones/rotaciones
     */
    public void actualizarAltura() {
        int alturaIzq = obtenerAltura(this.izquierdo);
        int alturaDer = obtenerAltura(this.derecho);
        this.altura = 1 + Math.max(alturaIzq, alturaDer);
    }

    /**
     * Retorna información del nodo como String
     * Útil para debugging y tooltip
     */
    @Override
    public String toString() {
        return "Valor: " + this.valor +
                "\nAltura: " + this.altura +
                "\nBalance: " + obtenerBalanceFactor();
    }
}