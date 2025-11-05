package com.avlvisualizer.avlvisualizer.ui;

import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;

import javafx.geometry.Insets;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.ScrollEvent;

import javafx.scene.paint.Color;
import javafx.geometry.Pos;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
// --- Imports Agregados ---
import com.avlvisualizer.avlvisualizer.models.ArbolAVLAnimado;
import com.avlvisualizer.avlvisualizer.ui.PanelReproductor;
// --- Fin Imports ---
import javafx.scene.input.MouseEvent;
import javafx.scene.input.MouseButton;
import javafx.application.Platform;
import javafx.stage.Window;
import com.avlvisualizer.avlvisualizer.models.SesionArbol;
import java.util.ArrayList;
import java.util.List;
// (Ya no se necesita 'import javafx.stage.Stage;')

// --- Imports para Persistencia (Cargar) ---
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
// --- Fin Imports ---


/**
 * PrincipalUI - Layout con 3 paneles
 */
public class PrincipalUI {

    public BorderPane root;
    private PanelControles panelControles;
    private PanelVisualizacion panelVisualizacion;
    // --- Atributo 'arbol' modificado ---
    private ArbolAVLAnimado arbol;
    private ListView<String> listaHistorial;
    private Label labelNodos;
    private Label labelAltura;
    private Label labelEstado;

    // Referencias
    private ScrollPane scrollPane;
    private javafx.scene.layout.Pane canvasPane;
    private List<SesionArbol> sesiones;
    private SesionArbol sesionActiva;

    // --- Atributo 'panelReproductor' agregado ---
    private PanelReproductor panelReproductor;

    // (Ya no se necesita 'stage' ni 'btnToggleFullscreen')
    private static final String SAVE_FILE = "avl_sessions.dat";


    /**
     * Constructor modificado para Cargar Sesiones
     */
    public PrincipalUI() { // <-- CAMBIO: Ya no recibe 'Stage'
        // --- 'arbol' instanciado como ArbolAVLAnimado ---
        this.arbol = new ArbolAVLAnimado();

        // --- LÓGICA DE CARGA (Persistencia) ---
        this.sesiones = cargarSesiones();

        if (this.sesiones.isEmpty()) {
            this.sesionActiva = new SesionArbol("Árbol Inicial");
            this.sesionActiva.guardarEstado(this.arbol);
            this.sesiones.add(this.sesionActiva);
        } else {
            this.sesionActiva = this.sesiones.get(0);
            this.sesionActiva.cargarEstado(this.arbol);
        }
        // --- FIN LÓGICA DE CARGA ---
    }

    /**
     * Carga las sesiones desde el archivo (Esto está perfecto)
     */
    @SuppressWarnings("unchecked")
    private List<SesionArbol> cargarSesiones() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            List<SesionArbol> sesionesCargadas = (List<SesionArbol>) ois.readObject();
            if (sesionesCargadas != null) {
                System.out.println("Sesiones cargadas exitosamente desde " + SAVE_FILE);
                return sesionesCargadas;
            }
        } catch (FileNotFoundException e) {
            System.out.println("No se encontró archivo de guardado. Creando nuevo historial.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al cargar sesiones: " + e.getMessage());
            e.printStackTrace();
        }
        return new ArrayList<>();
    }


    public BorderPane crearUI() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #2d2d2d;");

        // --- Inicialización de 'panelReproductor' ---
        // (El cast no es necesario ya que 'arbol' es del tipo correcto)
        this.panelReproductor = new PanelReproductor(this, arbol);

        root.setLeft(crearPanelIzquierdo());
        root.setCenter(crearPanelCentral());

        // --- Panel reproductor agregado a la zona derecha ---
        VBox panelDerecho = crearPanelDerecho(); // Panel de Historial
        VBox panelReproductorUI = this.panelReproductor.crearPanel(); // Panel de Reproductor

        // Contenedor para ambos paneles derechos
        VBox rightContainer = new VBox(0); // Sin espaciado
        rightContainer.getChildren().addAll(panelDerecho, panelReproductorUI);

        // Hacer que el panel de historial (y su lista) crezca,
        // mientras el reproductor mantiene su altura fija.
        VBox.setVgrow(panelDerecho, Priority.ALWAYS);

        root.setRight(rightContainer);
        // --- Fin cambio ---

        return root;
    }

    // ============ PANEL IZQUIERDO ============
    private VBox crearPanelIzquierdo() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #252526; -fx-border-color: #007ACC; -fx-border-width: 0 2 0 0;");
        panel.setPrefWidth(280);
        panel.setMinWidth(280);
        panel.setMaxWidth(280);

        panelControles = new PanelControles(arbol, this);
        panel.getChildren().add(panelControles.crearControles());

        return panel;
    }

    // ============ PANEL CENTRAL ============
    private VBox crearPanelCentral() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: #2d2d2d;");

        // Barra superior
        HBox barra = new HBox(20);
        barra.setPadding(new Insets(12, 15, 12, 15));
        barra.setStyle("-fx-background-color: #252526; -fx-border-color: #444; -fx-border-width: 1;");
        barra.setAlignment(Pos.CENTER_LEFT);

        labelNodos = new Label("NODOS: 0");
        labelNodos.setStyle("-fx-text-fill: #007ACC; -fx-font-size: 12;");

        labelAltura = new Label("ALTURA: 0");
        labelAltura.setStyle("-fx-text-fill: #007ACC; -fx-font-size: 12;");

        labelEstado = new Label("ESTADO: Vacío");
        labelEstado.setStyle("-fx-text-fill: #51cf66; -fx-font-size: 12;");

        Label info = new Label("Info: Pasa el cursor sobre un nodo");
        info.setStyle("-fx-text-fill: #888; -fx-font-size: 11;");

        Button btnZoomOut = new Button("-");
        Button btnZoomIn = new Button("+");
        btnZoomOut.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-padding: 1 6 1 6;");
        btnZoomIn.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-padding: 1 6 1 6;");

        Button btnGoToRoot = new Button("Centrar");
        btnGoToRoot.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 3 6 3 6;");

        // --- INICIO CAMBIO: Volvemos a añadir el botón "X" ---
        Button btnCerrar = new Button("X");
        btnCerrar.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-padding: 1 6 1 6; -fx-background-color: #f44747; -fx-text-fill: white;");

        btnCerrar.setOnAction(e -> {
            Platform.exit(); // Cierra la aplicación
        });

        barra.getChildren().addAll(labelNodos, labelAltura, labelEstado, new Label("  "), info, btnZoomOut, btnZoomIn, btnGoToRoot, btnCerrar); // <-- Botón "X" añadido
        HBox.setHgrow(info, Priority.ALWAYS);
        // --- FIN CAMBIO ---

        // (El resto del método es idéntico y correcto)

        panelVisualizacion = new PanelVisualizacion(arbol, this);
        canvasPane = panelVisualizacion.crearPanel();
        scrollPane = new ScrollPane();
        scrollPane.setContent(canvasPane);
        scrollPane.setStyle("-fx-background: #1a1a2e;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setFitToWidth(false);
        scrollPane.setFitToHeight(false);

        scrollPane.setOnScroll(event -> {
            if (event.isControlDown()) {
                double zoomFactor = 1.05;
                if (event.getDeltaY() < 0) {
                    zoomFactor = 1 / zoomFactor;
                }
                canvasPane.setScaleX(canvasPane.getScaleX() * zoomFactor);
                canvasPane.setScaleY(canvasPane.getScaleY() * zoomFactor);
                event.consume();
            }
        });

        btnZoomIn.setOnAction(e -> {
            double zoomFactor = 1.10;
            canvasPane.setScaleX(canvasPane.getScaleX() * zoomFactor);
            canvasPane.setScaleY(canvasPane.getScaleY() * zoomFactor);
        });
        btnZoomOut.setOnAction(e -> {
            double zoomFactor = 1 / 1.10;
            canvasPane.setScaleX(canvasPane.getScaleX() * zoomFactor);
            canvasPane.setScaleY(canvasPane.getScaleY() * zoomFactor);
        });

        btnGoToRoot.setOnAction(e -> {
            scrollPane.setHvalue(0.5);
            scrollPane.setVvalue(0.025);
        });

        final double[] dragStart = new double[2];
        final double[] scrollStart = new double[2];

        canvasPane.setOnMousePressed(event -> {
            if (event.isPrimaryButtonDown()) {
                dragStart[0] = event.getSceneX();
                dragStart[1] = event.getSceneY();
                scrollStart[0] = scrollPane.getHvalue();
                scrollStart[1] = scrollPane.getVvalue();
                event.consume();
            }
        });

        canvasPane.setOnMouseDragged(event -> {
            if (event.isPrimaryButtonDown()) {
                double deltaX = event.getSceneX() - dragStart[0];
                double deltaY = event.getSceneY() - dragStart[1];
                double hRange = canvasPane.getWidth() - scrollPane.getViewportBounds().getWidth();
                double vRange = canvasPane.getHeight() - scrollPane.getViewportBounds().getHeight();
                if (hRange > 0) {
                    scrollPane.setHvalue(scrollStart[0] - (deltaX / hRange));
                }
                if (vRange > 0) {
                    scrollPane.setVvalue(scrollStart[1] - (deltaY / vRange));
                }
                event.consume();
            }
        });

        panel.getChildren().addAll(barra, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        return panel;
    }

    // ============ PANEL DERECHO (Historial) ============
    private VBox crearPanelDerecho() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #252526; -fx-border-color: #007ACC; -fx-border-width: 0 0 0 2;");
        // Se quita el prefWidth/minWidth/maxWidth para que el contenedor padre lo gestione
        // panel.setPrefWidth(280);
        // panel.setMinWidth(280);
        // panel.setMaxWidth(280);

        Label titulo = new Label("HISTORIAL");
        titulo.setStyle("-fx-font-size: 13; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        HBox botones = new HBox(5);
        botones.setAlignment(Pos.CENTER);

        Button btnInicio = new Button("|<<");
        Button btnAtras = new Button("<");
        Button btnAdelante = new Button(">");
        Button btnFinal = new Button(">>|");

        for (Button btn : new Button[]{btnInicio, btnAtras, btnAdelante, btnFinal}) {
            btn.setPrefWidth(55);
            btn.setStyle("-fx-font-size: 11;");
        }
        botones.getChildren().addAll(btnInicio, btnAtras, btnAdelante, btnFinal);

        btnInicio.setOnAction(e -> {
            if (panelVisualizacion != null && panelVisualizacion.getAnimador() != null) {
                panelVisualizacion.getAnimador().irAlInicio();
            }
        });
        btnAtras.setOnAction(e -> {
            if (panelVisualizacion != null && panelVisualizacion.getAnimador() != null) {
                panelVisualizacion.getAnimador().irAtras();
            }
        });
        btnAdelante.setOnAction(e -> {
            if (panelVisualizacion != null && panelVisualizacion.getAnimador() != null) {
                panelVisualizacion.getAnimador().irAdelante();
            }
        });
        btnFinal.setOnAction(e -> {
            if (panelVisualizacion != null && panelVisualizacion.getAnimador() != null) {
                panelVisualizacion.getAnimador().irAlFinal();
            }
        });

        listaHistorial = new ListView<>();
        listaHistorial.setStyle("-fx-control-inner-background: #1e1e1e; -fx-text-fill: #cccccc;");

        listaHistorial.getItems().add("--- (Sin operaciones) ---");

        panel.getChildren().addAll(titulo, botones, listaHistorial);
        VBox.setVgrow(listaHistorial, Priority.ALWAYS);

        return panel;
    }

    // ============ GETTERS Y MÉTODOS PÚBLICOS ============

    // (Se quitó 'actualizarTextoBotonFullscreen')

    /**
     * Centra la vista en un nodo (sin cambios, está perfecto)
     */
    public void centrarVistaEnNodo(com.avlvisualizer.avlvisualizer.models.NodoAVL nodo) {
        if (nodo == null || scrollPane == null || canvasPane == null) {
            return;
        }

        double nodeX = nodo.posX;
        double nodeY = nodo.posY;

        double canvasWidth = canvasPane.getPrefWidth();
        double canvasHeight = canvasPane.getPrefHeight();
        double viewportWidth = scrollPane.getViewportBounds().getWidth();
        double viewportHeight = scrollPane.getViewportBounds().getHeight();

        if (canvasWidth <= viewportWidth || canvasHeight <= viewportHeight) {
            scrollPane.setHvalue(0.5);
            scrollPane.setVvalue(0.5);
            return;
        }

        double hValue = (nodeX - (viewportWidth / 2)) / (canvasWidth - viewportWidth);
        double vValue = (nodeY - (viewportHeight / 2)) / (canvasHeight - viewportHeight);

        hValue = Math.max(0, Math.min(1, hValue));
        vValue = Math.max(0, Math.min(1, vValue));

        scrollPane.setHvalue(hValue);
        scrollPane.setVvalue(vValue);
    }

    public Window getWindow() {
        if (root != null && root.getScene() != null) {
            return root.getScene().getWindow();
        }
        return null;
    }

    public ScrollPane getScrollPane() {
        return this.scrollPane;
    }

    // Getter de ArbolAVL modificado para devolver el tipo correcto
    public ArbolAVLAnimado getArbol() { return arbol; }
    public PanelVisualizacion getPanelVisualizacion() { return panelVisualizacion; }
    public PanelControles getPanelControles() { return panelControles; }
    public ListView<String> getListaHistorial() { return listaHistorial; }

    public List<SesionArbol> getSesiones() {
        return sesiones;
    }

    public SesionArbol getSesionActiva() {
        return sesionActiva;
    }

    public void setSesionActiva(SesionArbol sesion) {
        this.sesionActiva = sesion;
    }

    public void actualizarUI() {
        if (panelVisualizacion != null) {
            panelVisualizacion.redibujar();
        }
    }
    public Label getLabelNodos() { return labelNodos; }
    public Label getLabelAltura() { return labelAltura; }
    public Label getLabelEstado() { return labelEstado; }

    // --- CORRECCIÓN AQUÍ (Getter añadido) ---
    public PanelReproductor getPanelReproductor() {
        return this.panelReproductor;
    }
}