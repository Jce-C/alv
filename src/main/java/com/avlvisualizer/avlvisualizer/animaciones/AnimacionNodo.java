package com.avlvisualizer.avlvisualizer.animaciones;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Sistema de Estados de Animación
 * Cada operación (inserción, eliminación) se divide en pasos visuales
 */
public class AnimacionNodo {

    public enum TipoEstado {
        BUSQUEDA,      // Nodo está siendo visitado en búsqueda
        INSERCION,     // Nuevo nodo se inserta
        ROTACION,      // Nodo está rotando
        BALANCEO,      // Recalculando alturas
        COMPLETADO     // Operación finalizada
    }

    public static class EstadoAnimacion {
        public final int numeroEstado;
        public final TipoEstado tipo;
        public final String descripcion;
        public final List<PasoVisual> pasos;
        public final long duracionMs;

        public EstadoAnimacion(int num, TipoEstado tipo, String desc, long duracion) {
            this.numeroEstado = num;
            this.tipo = tipo;
            this.descripcion = desc;
            this.duracionMs = duracion;
            this.pasos = new ArrayList<>();
        }

        public void agregarPaso(PasoVisual paso) {
            this.pasos.add(paso);
        }
    }

    /**
     * Representa un cambio visual individual que debe animarse
     */
    public static class PasoVisual {
        public enum TipoPaso {
            MOVER_NODO,        // Nodo se mueve de A a B
            RESALTAR,          // Nodo se resalta
            DESRESALTAR,       // Se quita resalte
            DIBUJAR_LINEA,     // Se dibuja línea de recorrido
            ROTACION_VISUAL    // Efecto visual de rotación
        }

        public final TipoPaso tipo;
        public final Object target;  // NodoAVL o conexión
        public final double valorInicial;
        public final double valorFinal;
        public final String color;

        public PasoVisual(TipoPaso tipo, Object target, double inicial,
                          double final_, String color) {
            this.tipo = tipo;
            this.target = target;
            this.valorInicial = inicial;
            this.valorFinal = final_;
            this.color = color;
        }
    }

    /**
     * Manejador de velocidad para controlar duración de animaciones
     */
    public static class ControlVelocidad {
        private double velocidad; // 1.0 = velocidad normal, 0.5 = mitad, 2.0 = doble

        public ControlVelocidad(double velocidadInicial) {
            this.velocidad = velocidadInicial;
        }

        public long calcularDuracion(long duracionBase) {
            return (long) (duracionBase / velocidad);
        }

        public void setVelocidad(double v) {
            this.velocidad = Math.max(0.1, Math.min(5.0, v));
        }

        public double getVelocidad() {
            return velocidad;
        }
    }

    /**
     * Construye animación de búsqueda paso a paso
     */
    public static List<EstadoAnimacion> crearAnimacionBusqueda(
            Object nodoActual, Object nodoObjetivo, boolean esIzquierda, long duracionMs) {

        List<EstadoAnimacion> estados = new ArrayList<>();

        // Estado 1: Resaltar nodo actual
        EstadoAnimacion e1 = new EstadoAnimacion(1, TipoEstado.BUSQUEDA,
                "Visitando nodo", duracionMs);
        e1.agregarPaso(new PasoVisual(PasoVisual.TipoPaso.RESALTAR, nodoActual, 0, 1, "#FFD700"));
        estados.add(e1);

        // Estado 2: Dibujar línea de recorrido
        EstadoAnimacion e2 = new EstadoAnimacion(2, TipoEstado.BUSQUEDA,
                "Comparando valores", duracionMs);
        e2.agregarPaso(new PasoVisual(PasoVisual.TipoPaso.DIBUJAR_LINEA,
                new Object[]{nodoActual, nodoObjetivo}, 0, 1, "#00FF00"));
        estados.add(e2);

        return estados;
    }

    /**
     * Construye animación de inserción paso a paso
     */
    public static List<EstadoAnimacion> crearAnimacionInsercion(
            Object nodoNuevo, double posX, double posY, long duracionMs) {

        List<EstadoAnimacion> estados = new ArrayList<>();

        // Estado 1: Nodo aparece en esquina
        EstadoAnimacion e1 = new EstadoAnimacion(1, TipoEstado.INSERCION,
                "Nodo insertado", duracionMs);
        e1.agregarPaso(new PasoVisual(PasoVisual.TipoPaso.MOVER_NODO,
                nodoNuevo, 0, 1, null));
        estados.add(e1);

        // Estado 2: Nodo se desplaza a posición final
        EstadoAnimacion e2 = new EstadoAnimacion(2, TipoEstado.INSERCION,
                "Posicionando nodo", duracionMs);
        e2.agregarPaso(new PasoVisual(PasoVisual.TipoPaso.MOVER_NODO,
                nodoNuevo, 0, 1, null));
        estados.add(e2);

        return estados;
    }

    /**
     * Construye animación de rotación paso a paso
     */
    public static List<EstadoAnimacion> crearAnimacionRotacion(
            Object nodo1, Object nodo2, String tipoRotacion, long duracionMs) {

        List<EstadoAnimacion> estados = new ArrayList<>();

        // Estado 1: Marcar desequilibrio
        EstadoAnimacion e1 = new EstadoAnimacion(1, TipoEstado.ROTACION,
                "Desequilibrio detectado", duracionMs / 2);
        e1.agregarPaso(new PasoVisual(PasoVisual.TipoPaso.RESALTAR,
                nodo1, 0, 1, "#FF0000"));
        estados.add(e1);

        // Estado 2: Efectuar rotación
        EstadoAnimacion e2 = new EstadoAnimacion(2, TipoEstado.ROTACION,
                "Ejecutando " + tipoRotacion, duracionMs);
        e2.agregarPaso(new PasoVisual(PasoVisual.TipoPaso.ROTACION_VISUAL,
                new Object[]{nodo1, nodo2}, 0, 1, null));
        estados.add(e2);

        return estados;
    }
}