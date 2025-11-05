package com.avlvisualizer.avlvisualizer.ui;
import javafx.scene.control.ScrollPane;
import javafx.scene.Group; // <-- IMPORT
import javafx.scene.Node; // <-- IMPORT
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
import com.avlvisualizer.avlvisualizer.models.NodoAVL;
import com.avlvisualizer.avlvisualizer.animaciones.AnimadorNodos;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class PanelVisualizacion {

    private ArbolAVL arbol;
    private PrincipalUI principal;
    private Pane pane;
    private AnimadorNodos animador;

    private Map<NodoAVL, Circle> circulos;
    private Map<NodoAVL, Text> textos;
    private Map<NodoAVL, Text> balanceTextos;
    private Map<Circle, NodoAVL> circuloNodoMap;

    private static final double RADIO = 25;
    private static final double ESPACIO_Y = 100;
    private static final Random random = new Random();

    // --- INICIO CAMBIOS: Capa de dibujo y Tooltip ---
    private Group drawingLayer; // Capa para nodos/líneas que SÍ se borran
    private Label tooltipLabel; // Etiqueta para el hover
    // --- FIN CAMBIOS ---


    public PanelVisualizacion(ArbolAVL arbol, PrincipalUI principal) {
        this.arbol = arbol;
        this.principal = principal;
        this.animador = new AnimadorNodos(arbol, principal);
        this.circulos = new HashMap<>();
        this.textos = new HashMap<>();
        this.balanceTextos = new HashMap<>();
        this.circuloNodoMap = new HashMap<>();
    }
    public Pane getPane() {
        return this.pane;
    }

    // --- INICIO CAMBIOS: crearPanel() modificado ---
    public Pane crearPanel() {
        pane = new Pane();
        pane.setStyle("-fx-background-color: #1a1a2e;");
        pane.setPrefHeight(2000);
        pane.setPrefWidth(5000);

        // 1. Crear la capa de dibujo y añadirla al pane principal
        drawingLayer = new Group();
        pane.getChildren().add(drawingLayer);

        // 2. Crear el Tooltip UNA SOLA VEZ y añadirlo al pane principal
        tooltipLabel = new Label();
        tooltipLabel.setStyle("-fx-background-color: #2d2d2d; -fx-text-fill: #FFFFFF; " +
                "-fx-border-color: #007ACC; -fx-border-width: 1; -fx-padding: 5;");
        tooltipLabel.setFont(new Font("Arial", 11));
        tooltipLabel.setVisible(false); // Oculto por defecto
        pane.getChildren().add(tooltipLabel); // Añadido al 'pane', no al 'drawingLayer'


        redibujar();
        return pane;
    }
    // --- FIN CAMBIOS ---

    // --- INICIO CAMBIOS: redibujar() modificado ---
    public void redibujar() {
        if (pane.getWidth() == 0 || pane.getHeight() == 0) {
            return;
        }

        // 1. Actualizar contadores (como antes)
        actualizarContadores();

        // 2. Limpiar SOLO la capa de dibujo
        drawingLayer.getChildren().clear();
        // Ya NO se borra el tooltipLabel

        circulos.clear();
        textos.clear();
        balanceTextos.clear();
        circuloNodoMap.clear();

        // 3. Si el árbol está vacío, mostrar mensaje EN LA CAPA DE DIBUJO
        if (arbol.estaVacio()) {
            Label msg = new Label("Árbol vacío - Inserta valores");
            msg.setStyle("-fx-text-fill: #666; -fx-font-size: 18;");
            msg.setLayoutX(pane.getWidth() / 2 - 150);
            msg.setLayoutY(pane.getHeight() / 2 - 20);
            drawingLayer.getChildren().add(msg); // Añadir a la capa
            return;
        }


        // 4. Si hay nodos, redibujar todo desde cero

// --- INICIO DE LA CORRECCIÓN DE CENTRADO ---

// 1. Obtener el ScrollPane y el tamaño de la "ventana" (viewport)
        ScrollPane scrollPane = principal.getScrollPane();
        double viewportWidth = 0;
        double viewportHeight = 0;

        if (scrollPane != null) {
            // Obtenemos el tamaño de la parte visible del ScrollPane
            viewportWidth = scrollPane.getViewportBounds().getWidth();
            viewportHeight = scrollPane.getViewportBounds().getHeight();
        }

// 2. Calcular el ancho y alto que el ÁRBOL necesita
        int h = arbol.raiz.altura;
        double minLeafNodeWidth = (2 * RADIO) + 10; // (60px)
        double treeWidth = (Math.pow(2, h - 1) * minLeafNodeWidth);
        double treeHeight = (h * ESPACIO_Y) + 100; // (padding)

// 3. ¡LA CLAVE! El ancho del canvas es el MÁXIMO entre el árbol y la ventana
//    Esto asegura que si el árbol es pequeño (como en tu imagen),
//    el canvas se expanda para llenar la ventana.
        double finalPaneWidth = Math.max(treeWidth, viewportWidth);
        double finalPaneHeight = Math.max(treeHeight, viewportHeight);

        pane.setPrefWidth(finalPaneWidth);
        pane.setPrefHeight(finalPaneHeight);

// 4. La raíz se dibuja en el centro del canvas FINAL
        double rootX = finalPaneWidth / 2;

// 5. El offset de la raíz (distancia a sus hijos) se calcula basado en el ancho del ÁRBOL
        double initialOffset = treeWidth / 4;
        if (h == 1) { // Caso especial para un solo nodo
            initialOffset = 0;
        }

// 6. Dibujar
        dibujarRamas(arbol.raiz, rootX, 50, initialOffset);
        dibujarNodos(arbol.raiz, rootX, 50, initialOffset);
// --- FIN DE LA CORRECCIÓN ---

    }

    private String generarColorAleatorioHex() {
        String[] colores = {
                "#FF6B6B", "#4ECDC4", "#45B7D1", "#FFA07A",
                "#98D8C8", "#F7DC6F", "#BB8FCE", "#85C1E2"
        };
        return colores[random.nextInt(colores.length)];
    }

    private void actualizarContadores() {
        if (arbol.estaVacio()) {
            principal.getPanelControles().actualizarContador(0, 0, "Vacío");
            return;
        }
        int cantNodos = arbol.obtenerTodosNodos().size();
        int altura = arbol.raiz != null ? arbol.raiz.altura : 0;
        String estado = "Balanceado";
        principal.getPanelControles().actualizarContador(cantNodos, altura, estado);
    }

    // --- INICIO CAMBIOS: dibujarRamas() modificado ---
    private void dibujarRamas(NodoAVL nodo, double x, double y, double offset) {
        if (nodo == null) return;
        if (nodo.izquierdo != null) {
            double xIzq = x - offset;
            double yIzq = y + ESPACIO_Y;
            Line linea = new Line(x, y, xIzq, yIzq);
            linea.setStroke(Color.web("#00FF00"));
            linea.setStrokeWidth(2);
            drawingLayer.getChildren().add(linea); // Añadir a la capa
            dibujarRamas(nodo.izquierdo, xIzq, yIzq, offset / 2);
        }
        if (nodo.derecho != null) {
            double xDer = x + offset;
            double yDer = y + ESPACIO_Y;
            Line linea = new Line(x, y, xDer, yDer);
            linea.setStroke(Color.web("#00FF00"));
            linea.setStrokeWidth(2);
            drawingLayer.getChildren().add(linea); // Añadir a la capa
            dibujarRamas(nodo.derecho, xDer, yDer, offset / 2);
        }
    }
    // --- FIN CAMBIOS ---

    // --- INICIO CAMBIOS: dibujarNodos() modificado ---
    private void dibujarNodos(NodoAVL nodo, double x, double y, double offset) {
        if (nodo == null) return;
        nodo.posX = x;
        nodo.posY = y;
        dibujarNodos(nodo.izquierdo, x - offset, y + ESPACIO_Y, offset / 2);
        dibujarNodos(nodo.derecho, x + offset, y + ESPACIO_Y, offset / 2);

        Color color = Color.web("#FFFF00");
        // ... (lógica de color)
        if (nodo.colorVisualizacion != null && !nodo.colorVisualizacion.equals("random")) {
            switch (nodo.colorVisualizacion) {
                case "busqueda-color1": color = Color.web("#ff6b6b"); break;
                case "busqueda-color2": color = Color.web("#51cf66"); break;
                case "busqueda-color3": color = Color.web("#ffd43b"); break;
                case "busqueda-color4": color = Color.web("#a78bfa"); break;
            }
        } else if (nodo.colorVisualizacion != null && nodo.colorVisualizacion.equals("random")) {
            color = generarColorAleatorio();
        }

        Circle circulo = new Circle(x, y, RADIO);
        circulo.setFill(color);
        circulo.setStroke(Color.web("#FFFFFF"));
        circulo.setStrokeWidth(2);

        Text texto = new Text(String.valueOf(nodo.valor));
        texto.setFont(new Font("Arial", 18));
        texto.setFill(Color.BLACK);
        texto.setTextAlignment(TextAlignment.CENTER);
        double textWidth = texto.getLayoutBounds().getWidth();
        texto.setLayoutX(x - (textWidth / 2));
        texto.setLayoutY(y + 6);

        int balanceFactor = nodo.obtenerBalanceFactor();
        Text textoBalance = new Text(String.valueOf(balanceFactor));
        textoBalance.setFont(new Font("Arial", 12));
        textoBalance.setFill(Color.web("#FFD700"));
        textoBalance.setTextAlignment(TextAlignment.CENTER);
        double balanceWidth = textoBalance.getLayoutBounds().getWidth();
        textoBalance.setLayoutX(x - (balanceWidth / 2));
        textoBalance.setLayoutY(y - 35);

        // Hacer que los textos ignoren el ratón
        texto.setMouseTransparent(true);
        textoBalance.setMouseTransparent(true);

        drawingLayer.getChildren().addAll(circulo, texto, textoBalance); // Añadir a la capa
        circulos.put(nodo, circulo);
        textos.put(nodo, texto);
        balanceTextos.put(nodo, textoBalance);
        circuloNodoMap.put(circulo, nodo);

        configurarEventosNodo(circulo, nodo);
    }
    // --- FIN CAMBIOS ---

    // (Este método está bien como lo dejamos, sin clic derecho)
    private void configurarEventosNodo(Circle circulo, NodoAVL nodo) {
        circulo.setOnMouseEntered(event -> {
            mostrarTooltip(circulo, nodo);
        });
        circulo.setOnMouseExited(event -> {
            ocultarTooltip();
        });
        circulo.setOnMousePressed(event -> {
            if (event.isPrimaryButtonDown()) {
                event.consume();
            }
        });
        circulo.setOnMouseDragged(event -> {
            if (event.isPrimaryButtonDown()) {
                event.consume();
            }
        });
    }

    // --- INICIO CAMBIOS: mostrarTooltip() modificado ---
    private void mostrarTooltip(Circle circulo, NodoAVL nodo) {
        int balance = nodo.obtenerBalanceFactor();
        String info = "Valor: " + nodo.valor + "\nAltura: " + nodo.altura + "\nBalance: " + balance;

        // Ya no se crea aquí, solo se actualiza
        tooltipLabel.setText(info);
        tooltipLabel.setLayoutX(circulo.getCenterX() + 35);
        tooltipLabel.setLayoutY(circulo.getCenterY() - 30);
        tooltipLabel.setVisible(true);
        tooltipLabel.toFront(); // Asegurarse de que esté por encima
    }
    // --- FIN CAMBIOS ---

    private void ocultarTooltip() {
        if (tooltipLabel != null) {
            tooltipLabel.setVisible(false);
        }
    }

    private Color generarColorAleatorio() {
        Color[] colores = {
                Color.web("#FF6B6B"), Color.web("#4ECDC4"), Color.web("#45B7D1"),
                Color.web("#FFA07A"), Color.web("#98D8C8"), Color.web("#F7DC6F"),
                Color.web("#BB8FCE"), Color.web("#85C1E2")
        };
        return colores[random.nextInt(colores.length)];
    }
    public void guardarEstadoActual() {
        if (animador != null) {
            animador.guardarEstado("Op", "");
        }
    }
    public AnimadorNodos getAnimador() {
        return animador;
    }
}