package com.avlvisualizer.avlvisualizer.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import com.avlvisualizer.avlvisualizer.models.ArbolAVLAnimado;
import com.avlvisualizer.avlvisualizer.models.ArbolAVLAnimado.PasoOperacion;

import java.util.List;

/**
 * Panel de control para reproducción de animaciones paso a paso
 */
public class PanelReproductor {

    private PrincipalUI principal;
    private ArbolAVLAnimado arbolAnimado;

    // Componentes
    private Slider sliderVelocidad;
    private Label labelVelocidad;
    private Label labelPasoActual;
    private ListView<String> listaPasos;
    private HBox controlesPasos;
    private Button btnAnterior;
    private Button btnProximo;
    private Button btnPlay;
    private Button btnPausa;
    private Label labelDescripcion;

    // Estado
    private int pasoActual = -1;
    private boolean enReproduccion = false;
    private long velocidadMs = 800;

    public PanelReproductor(PrincipalUI principal, ArbolAVLAnimado arbol) {
        this.principal = principal;
        this.arbolAnimado = arbol;
    }

    public VBox crearPanel() {
        VBox panelPrincipal = new VBox(10);
        panelPrincipal.setPadding(new Insets(15));
        panelPrincipal.setStyle("-fx-background-color: #252526;");

        // ===== SECCIÓN: CONTROL DE VELOCIDAD =====
        VBox seccionVelocidad = crearSeccionVelocidad();

        // ===== SECCIÓN: CONTROLES DE REPRODUCCIÓN =====
        VBox seccionControles = crearSeccionControles();

        // ===== SECCIÓN: LISTA DE PASOS =====
        VBox seccionPasos = crearSeccionPasos();

        // ===== DESCRIPCIÓN DEL PASO ACTUAL =====
        VBox seccionDescripcion = crearSeccionDescripcion();

        panelPrincipal.getChildren().addAll(
                seccionVelocidad,
                new Separator(),
                seccionControles,
                new Separator(),
                seccionPasos,
                seccionDescripcion
        );

        VBox.setVgrow(seccionPasos, Priority.ALWAYS);

        return panelPrincipal;
    }

    // ========== CREAR SECCIONES ==========

    private VBox crearSeccionVelocidad() {
        VBox seccion = new VBox(8);

        Label titulo = new Label("VELOCIDAD DE ANIMACIÓN");
        titulo.setStyle("-fx-font-size: 11; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        HBox sliderBox = new HBox(10);
        sliderBox.setAlignment(Pos.CENTER);

        Label labelLento = new Label("Lento");
        labelLento.setStyle("-fx-font-size: 9; -fx-text-fill: #888;");

        sliderVelocidad = new Slider(0.25, 4.0, 1.0);
        sliderVelocidad.setPrefWidth(150);
        sliderVelocidad.setStyle("-fx-control-inner-background: #1e1e1e;");
        sliderVelocidad.setOnMouseReleased(e -> actualizarVelocidad());

        labelVelocidad = new Label("1.0x");
        labelVelocidad.setStyle("-fx-font-size: 11; -fx-text-fill: #007ACC; -fx-font-weight: bold;");
        labelVelocidad.setPrefWidth(35);

        Label labelRapido = new Label("Rápido");
        labelRapido.setStyle("-fx-font-size: 9; -fx-text-fill: #888;");

        sliderBox.getChildren().addAll(labelLento, sliderVelocidad, labelVelocidad, labelRapido);

        // Info de velocidad
        Label infoVelocidad = new Label("Ajusta la duración de cada animación");
        infoVelocidad.setStyle("-fx-font-size: 10; -fx-text-fill: #666;");

        seccion.getChildren().addAll(titulo, sliderBox, infoVelocidad);
        return seccion;
    }

    private VBox crearSeccionControles() {
        VBox seccion = new VBox(8);

        Label titulo = new Label("REPRODUCCIÓN");
        titulo.setStyle("-fx-font-size: 11; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        // Barra de controles
        controlesPasos = new HBox(8);
        controlesPasos.setAlignment(Pos.CENTER);

        btnAnterior = new Button("⏮ Anterior");
        btnAnterior.setStyle("-fx-font-size: 10; -fx-padding: 8px 12px;");
        btnAnterior.setOnAction(e -> irPasoAnterior());

        btnPlay = new Button("▶ Reproducir");
        btnPlay.setStyle("-fx-font-size: 10; -fx-padding: 8px 12px; -fx-background-color: #6a9955;");
        btnPlay.setOnAction(e -> reproducirTodos());

        btnProximo = new Button("Siguiente ⏭");
        btnProximo.setStyle("-fx-font-size: 10; -fx-padding: 8px 12px;");
        btnProximo.setOnAction(e -> irProximoPaso());

        btnPausa = new Button("⏸ Pausar");
        btnPausa.setStyle("-fx-font-size: 10; -fx-padding: 8px 12px; -fx-background-color: #d4a574;");
        btnPausa.setDisable(true);
        btnPausa.setOnAction(e -> detenerReproduccion());

        controlesPasos.getChildren().addAll(btnAnterior, btnPlay, btnProximo, btnPausa);
        HBox.setHgrow(btnPlay, Priority.ALWAYS);

        // Indicador de paso
        HBox indicador = new HBox(5);
        indicador.setAlignment(Pos.CENTER);
        indicador.setStyle("-fx-background-color: #1e1e1e; -fx-padding: 8; -fx-border-radius: 5;");

        Label labelIndicador = new Label("Paso:");
        labelIndicador.setStyle("-fx-text-fill: #888;");

        labelPasoActual = new Label("—");
        labelPasoActual.setStyle("-fx-text-fill: #007ACC; -fx-font-size: 12; -fx-font-weight: bold;");

        indicador.getChildren().addAll(labelIndicador, labelPasoActual);

        seccion.getChildren().addAll(titulo, controlesPasos, indicador);
        return seccion;
    }

    private VBox crearSeccionPasos() {
        VBox seccion = new VBox(8);

        Label titulo = new Label("SECUENCIA DE PASOS");
        titulo.setStyle("-fx-font-size: 11; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        listaPasos = new ListView<>();
        listaPasos.setStyle("-fx-control-inner-background: #1e1e1e; -fx-text-fill: #cccccc;");
        listaPasos.setPrefHeight(250);

        // Evento cuando se selecciona un paso
        listaPasos.setOnMouseClicked(e -> {
            int index = listaPasos.getSelectionModel().getSelectedIndex();
            if (index >= 0) {
                irAPaso(index);
            }
        });

        seccion.getChildren().addAll(titulo, listaPasos);
        return seccion;
    }

    private VBox crearSeccionDescripcion() {
        VBox seccion = new VBox(5);
        seccion.setPadding(new Insets(10));
        seccion.setStyle("-fx-background-color: #1e1e1e; -fx-border-radius: 5; -fx-border-color: #444;");

        Label tituloDesc = new Label("PASO ACTUAL");
        tituloDesc.setStyle("-fx-font-size: 10; -fx-text-fill: #888; -fx-font-weight: bold;");

        labelDescripcion = new Label("Selecciona un paso o usa 'Reproducir'");
        labelDescripcion.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-wrap-text: true;");
        labelDescripcion.setWrapText(true);

        seccion.getChildren().addAll(tituloDesc, labelDescripcion);
        return seccion;
    }

    // ========== MÉTODOS DE CONTROL ==========

    /**
     * Actualiza velocidad basada en slider
     */
    private void actualizarVelocidad() {
        double velocidad = sliderVelocidad.getValue();
        labelVelocidad.setText(String.format("%.2fx", velocidad));

        // Velocidad normal = 800ms, se ajusta según slider
        velocidadMs = (long) (800 / velocidad);
    }

    /**
     * Carga una operación animada y muestra sus pasos
     */
    public void cargarOperacion(ArbolAVLAnimado.OperacionAnimada operacion) {
        listaPasos.getItems().clear();
        pasoActual = -1;

        if (operacion == null) {
            labelPasoActual.setText("—");
            labelDescripcion.setText("Sin operación cargada");
            btnPlay.setDisable(true);
            btnAnterior.setDisable(true);
            btnProximo.setDisable(true);
            return;
        }

        // Agregar todos los pasos a la lista
        for (int i = 0; i < operacion.pasos.size(); i++) {
            PasoOperacion paso = operacion.pasos.get(i);
            String item = String.format("[%d] %s: %s", i + 1,
                    paso.tipo.name(), paso.descripcion);
            listaPasos.getItems().add(item);
        }

        btnPlay.setDisable(false);
        btnAnterior.setDisable(true);
        btnProximo.setDisable(false);

        // Ir al primer paso
        irAPaso(0);
    }

    /**
     * Navega a un paso específico
     */
    private void irAPaso(int index) {
        if (arbolAnimado.obtenerOperacionesAnimadas().isEmpty()) return;

        ArbolAVLAnimado.OperacionAnimada operacion =
                arbolAnimado.obtenerOperacionesAnimadas()
                        .get(arbolAnimado.obtenerOperacionesAnimadas().size() - 1);

        if (index < 0 || index >= operacion.pasos.size()) return;

        pasoActual = index;
        PasoOperacion paso = operacion.pasos.get(index);

        // Actualizar UI
        labelPasoActual.setText((index + 1) + " / " + operacion.pasos.size());
        labelDescripcion.setText(paso.descripcion);

        // Resaltar en lista
        listaPasos.getSelectionModel().select(index);
        listaPasos.scrollTo(index);

        // Habilitar/deshabilitar botones
        btnAnterior.setDisable(index == 0);
        btnProximo.setDisable(index == operacion.pasos.size() - 1);

        // Visualizar cambios en el árbol
        visualizarPaso(paso, index);
    }

    /**
     * Ir al paso anterior
     */
    private void irPasoAnterior() {
        if (pasoActual > 0) {
            irAPaso(pasoActual - 1);
        }
    }

    /**
     * Ir al próximo paso
     */
    private void irProximoPaso() {
        if (arbolAnimado.obtenerOperacionesAnimadas().isEmpty()) return;

        ArbolAVLAnimado.OperacionAnimada operacion =
                arbolAnimado.obtenerOperacionesAnimadas()
                        .get(arbolAnimado.obtenerOperacionesAnimadas().size() - 1);

        if (pasoActual < operacion.pasos.size() - 1) {
            irAPaso(pasoActual + 1);
        }
    }

    /**
     * Reproduce todos los pasos automáticamente
     */
    private void reproducirTodos() {
        enReproduccion = true;
        btnPlay.setDisable(true);
        btnPausa.setDisable(false);
        btnAnterior.setDisable(true);
        btnProximo.setDisable(true);

        reproducirSiguiente();
    }

    /**
     * Reproduce el siguiente paso con delay
     */
    private void reproducirSiguiente() {
        if (!enReproduccion) return;

        if (arbolAnimado.obtenerOperacionesAnimadas().isEmpty()) {
            detenerReproduccion();
            return;
        }

        ArbolAVLAnimado.OperacionAnimada operacion =
                arbolAnimado.obtenerOperacionesAnimadas()
                        .get(arbolAnimado.obtenerOperacionesAnimadas().size() - 1);

        if (pasoActual < operacion.pasos.size() - 1) {
            pasoActual++;
            irAPaso(pasoActual);

            // Programar siguiente paso
            javafx.application.Platform.runLater(() -> {
                try {
                    Thread.sleep(velocidadMs);
                    reproducirSiguiente();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            });
        } else {
            detenerReproduccion();
        }
    }

    /**
     * Detiene la reproducción
     */
    private void detenerReproduccion() {
        enReproduccion = false;
        btnPlay.setDisable(false);
        btnPausa.setDisable(true);
        btnAnterior.setDisable(pasoActual == 0);
        btnProximo.setDisable(pasoActual >=
                (arbolAnimado.obtenerOperacionesAnimadas().isEmpty() ? 0 :
                        arbolAnimado.obtenerOperacionesAnimadas()
                                .get(arbolAnimado.obtenerOperacionesAnimadas().size() - 1)
                                .pasos.size() - 1));
    }

    /**
     * Visualiza un paso específico en el árbol
     */
    private void visualizarPaso(PasoOperacion paso, int index) {
        if (principal == null || principal.getPanelVisualizacion() == null) return;

        // Aquí se aplicaría la visualización (resalte, animación, etc.)
        // Por ahora, redibujar para mostrar cambios
        principal.getPanelVisualizacion().redibujar();
    }

    // ===== GETTERS =====

    public long getVelocidadMs() {
        return velocidadMs;
    }

    public int getPasoActual() {
        return pasoActual;
    }

    public boolean estaEnReproduccion() {
        return enReproduccion;
    }
}