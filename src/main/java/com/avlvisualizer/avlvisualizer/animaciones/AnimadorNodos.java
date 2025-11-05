package com.avlvisualizer.avlvisualizer.animaciones;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import com.avlvisualizer.avlvisualizer.models.NodoAVL;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
import com.avlvisualizer.avlvisualizer.models.EstadoArbol;
import com.avlvisualizer.avlvisualizer.ui.PrincipalUI; // <-- IMPORTANTE
import java.util.ArrayList;
import java.util.List;

/**
 * Clase AnimadorNodos: Maneja las animaciones suaves del árbol
 */
public class AnimadorNodos {

    private ArbolAVL arbol;
    private PrincipalUI principal; // <-- CAMBIO 1 (Añadido)
    private List<EstadoArbol> historial;
    private int indiceActual;

    // Para animaciones
    private AnimationTimer animationTimer;
    private boolean animando;
    private double velocidadAnimacion; // 0.0 a 1.0

    // ============ CONSTRUCTOR ============
    // CAMBIO 2 (Constructor modificado)
    public AnimadorNodos(ArbolAVL arbol, PrincipalUI principal) {
        this.arbol = arbol;
        this.principal = principal; // <-- Añadido
        this.historial = new ArrayList<>();
        this.indiceActual = -1;
        this.velocidadAnimacion = 0.05; // 5% por frame
        this.animando = false;

        // Guardar estado inicial (árbol vacío)
        guardarEstado("Inicio", "");
    }

    // ============ GUARDAR ESTADOS (HISTORIAL) ============

    /**
     * Guarda el estado actual del árbol en el historial
     */
    public void guardarEstado(String operacion, String detalle) {
        if (indiceActual < historial.size() - 1) {
            historial = new ArrayList<>(historial.subList(0, indiceActual + 1));
        }

        EstadoArbol nuevoEstado = new EstadoArbol(
                arbol.raiz,
                operacion,
                detalle,
                historial.size() + 1
        );

        historial.add(nuevoEstado);
        indiceActual = historial.size() - 1;
    }

    /**
     * Retorna la lista completa del historial
     */
    public List<EstadoArbol> obtenerHistorial() {
        return historial;
    }

    /**
     * Retorna el estado actual
     */
    public EstadoArbol obtenerEstadoActual() {
        if (indiceActual >= 0 && indiceActual < historial.size()) {
            return historial.get(indiceActual);
        }
        return null;
    }

    // ============ NAVEGACIÓN POR HISTORIAL (CAMBIO 3: LLAMADAS A CENTRAR) ============

    /**
     * Ir al estado anterior (Atrás)
     */
    public boolean irAtras() {
        if (indiceActual > 0) {
            indiceActual--;
            restaurarEstado(indiceActual);
            centrarVistaEnOperacion(); // <-- AÑADIDO
            return true;
        }
        return false;
    }

    /**
     * Ir al estado siguiente (Adelante)
     */
    public boolean irAdelante() {
        if (indiceActual < historial.size() - 1) {
            indiceActual++;
            restaurarEstado(indiceActual);
            centrarVistaEnOperacion(); // <-- AÑADIDO
            return true;
        }
        return false;
    }

    /**
     * Ir al inicio del historial
     */
    public void irAlInicio() {
        if (indiceActual != 0) {
            indiceActual = 0;
            restaurarEstado(0);
            centrarVistaEnOperacion(); // <-- AÑADIDO
        }
    }

    /**
     * Ir al final del historial
     */
    public void irAlFinal() {
        if (indiceActual != historial.size() - 1) {
            indiceActual = historial.size() - 1;
            restaurarEstado(indiceActual);
            centrarVistaEnOperacion(); // <-- AÑADIDO
        }
    }

    /**
     * Ir a un estado específico del historial
     */
    public void irAEstado(int indice) {
        if (indice >= 0 && indice < historial.size() && indice != indiceActual) {
            indiceActual = indice;
            restaurarEstado(indice);
            centrarVistaEnOperacion(); // <-- AÑADIDO
        }
    }

    // ============ RESTAURAR ESTADOS ============

    /**
     * Restaura el árbol a un estado específico del historial
     */
    private void restaurarEstado(int indice) {
        if (indice >= 0 && indice < historial.size()) {
            EstadoArbol estado = historial.get(indice);
            arbol.raiz = estado.restaurarArbol();

            // IMPORTANTE: Forzar el redibujado AHORA.
            // Esto calcula las nuevas coordenadas (posX/Y) de los nodos.
            if (principal != null && principal.getPanelVisualizacion() != null) {
                principal.getPanelVisualizacion().redibujar();
            }
        }
    }

    // ============ CAMBIO 4: MÉTODO NUEVO ============

    /**
     * Parsea la operación del historial y centra la vista en el nodo afectado.
     */
    private void centrarVistaEnOperacion() {
        // Asegurarse de que todo esté listo (UI y árbol)
        if (principal == null || historial.isEmpty() || arbol.raiz == null) return;

        EstadoArbol estado = obtenerEstadoActual();
        if (estado == null) return;

        String detalle = estado.getDetalleOperacion(); // ej: "Rotación... en nodo 10"
        String operacion = estado.getOperacion();     // ej: "Insertado: 5"

        int valorNodo = -1;

        try {
            // Intenta buscar el nodo en el "detalle" (Ej: "Rotación Derecha en nodo 10")
            if (detalle != null && detalle.contains("nodo ")) {
                String[] parts = detalle.split("nodo ");
                valorNodo = Integer.parseInt(parts[1].split(" ")[0].trim());
            }
            // Si no, búscalo en la "operación" (Ej: "Insertado: 5")
            else if (operacion != null && operacion.contains(": ")) {
                String[] parts = operacion.split(": ");
                valorNodo = Integer.parseInt(parts[1].split(" ")[0].trim());
            }
        } catch (Exception e) {
            // No se pudo parsear (ej. "Inicio"), no hace nada
        }

        if (valorNodo != -1) {
            // Busca el nodo en el árbol actual
            com.avlvisualizer.avlvisualizer.models.NodoAVL nodo = arbol.buscar(valorNodo);
            if (nodo != null) {
                // Llama a la función de centrado de PrincipalUI
                // (Esto usa las coordenadas (posX/Y) que se acaban de
                // calcular en 'restaurarEstado()' -> 'redibujar()')
                principal.centrarVistaEnNodo(nodo);
            }
        }
    }

    // ============ ANIMACIONES ============

    /**
     * Inicia la animación suave de movimiento de nodos
     */
    public void iniciarAnimacion() {
        if (animando) return;

        animando = true;

        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                boolean todosAnimados = animar();

                if (todosAnimados) {
                    animando = false;
                    this.stop();
                }
            }
        };

        animationTimer.start();
    }

    /**
     * Anima un frame de movimiento de nodos
     */
    private boolean animar() {
        List<NodoAVL> todosNodos = arbol.obtenerTodosNodos();
        boolean todoTerminado = true;

        for (NodoAVL nodo : todosNodos) {
            // Interpolar posición X
            if (Math.abs(nodo.posX - nodo.targetX) > 1) {
                nodo.posX += (nodo.targetX - nodo.posX) * velocidadAnimacion;
                todoTerminado = false;
            } else {
                nodo.posX = nodo.targetX;
            }

            // Interpolar posición Y
            if (Math.abs(nodo.posY - nodo.targetY) > 1) {
                nodo.posY += (nodo.targetY - nodo.posY) * velocidadAnimacion;
                todoTerminado = false;
            } else {
                nodo.posY = nodo.targetY;
            }
        }

        return todoTerminado;
    }

    /**
     * Detiene la animación actual
     */
    public void detenerAnimacion() {
        if (animationTimer != null) {
            animationTimer.stop();
        }
        animando = false;
    }

    /**
     * Cambia la velocidad de animación
     */
    public void setVelocidadAnimacion(double velocidad) {
        this.velocidadAnimacion = Math.max(0.01, Math.min(0.5, velocidad));
    }

    // ============ UTILIDADES ============

    /**
     * Retorna si hay animación en curso
     */
    public boolean estaAnimando() {
        return animando;
    }

    /**
     * Retorna el índice actual en el historial
     */
    public int obtenerIndiceActual() {
        return indiceActual;
    }

    /**
     * Retorna el total de estados en el historial
     */
    public int obtenerTotalEstados() {
        return historial.size();
    }

    /**
     * Verifica si se puede ir atrás
     */
    public boolean puedeIrAtras() {
        return indiceActual > 0;
    }

    /**
     * Verifica si se puede ir adelante
     */
    public boolean puedeIrAdelante() {
        return indiceActual < historial.size() - 1;
    }

    /**
     * Limpia el historial (para empezar de nuevo)
     */
    public void limpiarHistorial() {
        historial.clear();
        indiceActual = -1;
        guardarEstado("Inicio", "");
    }

    /**
     * Retorna un string con información del historial actual
     */
    public String obtenerInfoEstado() {
        if (indiceActual >= 0 && indiceActual < historial.size()) {
            EstadoArbol estado = historial.get(indiceActual);
            return estado.toString();
        }
        return "Estado: Vacío";
    }
}