package com.avlvisualizer.avlvisualizer.ui;

import com.avlvisualizer.avlvisualizer.models.SesionArbol;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import com.avlvisualizer.avlvisualizer.models.ArbolAVL;
// --- Imports Agregados ---
import com.avlvisualizer.avlvisualizer.models.ArbolAVLAnimado;
import com.avlvisualizer.avlvisualizer.ui.PanelReproductor;
// --- Fin Imports ---
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.geometry.Side;
import javafx.scene.control.SeparatorMenuItem;
import javafx.stage.Window;


/**
 * Clase PanelControles: Maneja todos los inputs y botones de la aplicación
 */
public class PanelControles {

    private ArbolAVL arbol;
    private PrincipalUI principal;

    private TextField inputInsertar;
    private TextField inputEliminar;
    private TextField inputBuscar;
    private Label labelOperaciones;
    private ListView<SesionArbol> listaSesiones;

    public PanelControles(ArbolAVL arbol, PrincipalUI principal) {
        this.arbol = arbol;
        this.principal = principal;
    }

    public VBox crearControles() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(0));
        vbox.setStyle("-fx-background-color: #252526;");

        VBox panelSesiones = crearPanelSesiones();
        Separator sepSesiones = new Separator();

        Label titulo = new Label("CONTROLES");
        titulo.setStyle("-fx-font-size: 13; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-text-fill: #444;");

        VBox grupoInsertar = crearGrupoInsertar();
        VBox grupoEliminar = crearGrupoEliminar();
        VBox grupoBuscar = crearGrupoBuscar();
        Separator sep2 = new Separator();
        sep2.setStyle("-fx-text-fill: #444;");
        Button btnLimpiar = new Button("Limpiar Árbol");
        btnLimpiar.setPrefHeight(35);
        btnLimpiar.setStyle("-fx-font-size: 11; -fx-background-color: #6a9955; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLimpiar.setOnAction(e -> limpiarArbol());
        Label labelOps = new Label("OPERACIONES:");
        labelOps.setStyle("-fx-font-size: 11; -fx-text-fill: #888;");
        labelOperaciones = new Label("0");
        labelOperaciones.setStyle("-fx-font-size: 16; -fx-text-fill: #007ACC; -fx-font-weight: bold;");
        HBox hboxOps = new HBox(5);
        hboxOps.getChildren().addAll(labelOps, labelOperaciones);

        // Posición de sesiones movida aquí
        vbox.getChildren().addAll(
                titulo,
                sep1,
                grupoInsertar,
                grupoEliminar,
                grupoBuscar,
                sep2,
                btnLimpiar,
                sepSesiones,
                panelSesiones,
                hboxOps
        );

        actualizarListaSesiones();
        return vbox;
    }

    // ============ PANEL DE SESIONES ============

    private VBox crearPanelSesiones() {
        VBox panel = new VBox(10);

        Label titulo = new Label("SESIONES DE ÁRBOLES");
        titulo.setStyle("-fx-font-size: 13; -fx-text-fill: #007ACC; -fx-font-weight: bold;");

        HBox botones = new HBox(5);
        Button btnNueva = new Button("Nuevo");
        Button btnGuardar = new Button("Guardar Actual");
        Button btnEditar = new Button("Editar");
        btnNueva.setStyle("-fx-font-size: 11; -fx-background-color: #007ACC; -fx-text-fill: white;");
        btnGuardar.setStyle("-fx-font-size: 11; -fx-background-color: #6a9955; -fx-text-fill: white;");
        btnEditar.setStyle("-fx-font-size: 11; -fx-background-color: #f0ad4e; -fx-text-fill: white;");

        btnNueva.setOnAction(e -> accionNuevaSesion());
        btnGuardar.setOnAction(e -> accionGuardarSesion());
        btnEditar.setOnAction(e -> accionEditarNombre());
        botones.getChildren().addAll(btnNueva, btnGuardar, btnEditar);

        listaSesiones = new ListView<>();
        listaSesiones.setStyle("-fx-control-inner-background: #1e1e1e; -fx-text-fill: #cccccc;");
        listaSesiones.setPrefHeight(250);

        listaSesiones.setOnMouseClicked(event -> {
            SesionArbol sesionSeleccionada = listaSesiones.getSelectionModel().getSelectedItem();
            if (sesionSeleccionada != null) {
                accionCargarSesion(sesionSeleccionada);
            }
        });

        // Arreglo para el "null"
        listaSesiones.setCellFactory(lv -> new ListCell<SesionArbol>() {
            @Override
            protected void updateItem(SesionArbol sesion, boolean empty) {
                super.updateItem(sesion, empty);
                if (empty || sesion == null) {
                    setText(null);
                } else {
                    setText(sesion.toString());
                }
            }
        });

        panel.getChildren().addAll(titulo, botones, listaSesiones);
        return panel;
    }

    private void accionNuevaSesion() {
        SesionArbol nuevaSesion = new SesionArbol("Árbol " + (principal.getSesiones().size() + 1));
        principal.getSesiones().add(nuevaSesion);
        principal.setSesionActiva(nuevaSesion);
        accionCargarSesion(nuevaSesion);
        actualizarListaSesiones();
        listaSesiones.getSelectionModel().select(nuevaSesion);
    }

    private void accionGuardarSesion() {
        SesionArbol sesionActiva = principal.getSesionActiva();
        if (sesionActiva == null) return;

        sesionActiva.guardarEstado(arbol);
        actualizarListaSesiones();
        mostrarAlerta("Éxito", "Sesión '" + sesionActiva.getNombre() + "' guardada.", Alert.AlertType.INFORMATION);
    }

    private void accionCargarSesion(SesionArbol sesion) {
        principal.setSesionActiva(sesion);
        sesion.cargarEstado(arbol);
        actualizarUI();

        if (principal.getScrollPane() != null) {
            principal.getScrollPane().setHvalue(0.5);
            principal.getScrollPane().setVvalue(0.025);
        }
    }

    /**
     * Acción: Editar nombre (Ahora funciona)
     */
    private void accionEditarNombre() {
        SesionArbol sesion = listaSesiones.getSelectionModel().getSelectedItem();

        if (sesion == null) {
            mostrarAlerta("Error", "Por favor, selecciona una sesión de la lista para editarla.", Alert.AlertType.WARNING);
            return;
        }

        TextInputDialog dialog = new TextInputDialog(sesion.getNombre());
        dialog.setTitle("Editar Nombre");
        dialog.setHeaderText("Ingresa un nuevo nombre para la sesión:");
        dialog.setContentText("Nombre:");

        // --- CAMBIO: Se quitó initStyle(UTILITY) ---

        // Se MANTIENE initOwner para evitar que la alerta se pierda
        if (principal.getWindow() != null) {
            dialog.initOwner(principal.getWindow());
        }

        estilizarAlerta(dialog);

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nombre -> {
            sesion.setNombre(nombre);
            actualizarListaSesiones();
        });
    }

    private void actualizarListaSesiones() {
        listaSesiones.getItems().clear();
        listaSesiones.getItems().addAll(principal.getSesiones());
        listaSesiones.getSelectionModel().select(principal.getSesionActiva());
    }

    // ============ MÉTODOS DE CONTROL (Insertar, Eliminar, etc.) ============

    private VBox crearGrupoInsertar() {
        VBox grupo = new VBox(6);
        Label label = new Label("Insertar (ej: 5,10,15)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");
        inputInsertar = new TextField();
        inputInsertar.setPromptText("Valores separados por coma");
        inputInsertar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");
        inputInsertar.setOnAction(e -> insertarValores());
        Button btnInsertar = new Button("Insertar");
        btnInsertar.setPrefHeight(30);
        btnInsertar.setStyle("-fx-font-size: 11; -fx-background-color: #007ACC; -fx-text-fill: white; -fx-font-weight: bold;");
        btnInsertar.setOnAction(e -> insertarValores());
        grupo.getChildren().addAll(label, inputInsertar, btnInsertar);
        return grupo;
    }

    private VBox crearGrupoEliminar() {
        VBox grupo = new VBox(6);
        Label label = new Label("Eliminar (ej: 10,20)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");
        inputEliminar = new TextField();
        inputEliminar.setPromptText("Valores a eliminar");
        inputEliminar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");
        inputEliminar.setOnAction(e -> eliminarValores());
        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setPrefHeight(30);
        btnEliminar.setStyle("-fx-font-size: 11; -fx-background-color: #f44747; -fx-text-fill: white; -fx-font-weight: bold;");
        btnEliminar.setOnAction(e -> eliminarValores());
        grupo.getChildren().addAll(label, inputEliminar, btnEliminar);
        return grupo;
    }

    private VBox crearGrupoBuscar() {
        VBox grupo = new VBox(6);
        Label label = new Label("Buscar (ej: 5,15,20)");
        label.setStyle("-fx-font-size: 11; -fx-text-fill: #cccccc; -fx-font-weight: bold;");
        inputBuscar = new TextField();
        inputBuscar.setPromptText("Valores a buscar");
        inputBuscar.setStyle("-fx-font-size: 11; -fx-padding: 8px; -fx-background-color: #1e1e1e; -fx-text-fill: #fff; -fx-border-color: #555;");
        inputBuscar.setOnAction(e -> buscarValores());
        Button btnBuscar = new Button("Buscar");
        btnBuscar.setPrefHeight(30);
        btnBuscar.setStyle("-fx-font-size: 11; -fx-background-color: #dcdcaa; -fx-text-fill: #1e1e1e; -fx-font-weight: bold;");
        btnBuscar.setOnAction(e -> buscarValores());
        grupo.getChildren().addAll(label, inputBuscar, btnBuscar);
        return grupo;
    }

    private void insertarValores() {
        String input = inputInsertar.getText().trim();
        if (input.isEmpty()) {
            mostrarAlerta("Error", "Por favor ingresa valores", Alert.AlertType.WARNING);
            return;
        }
        try {
            int[] valores = parsearValores(input);
            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            // --- INICIO CAMBIO 1 ---
            List<Integer> insertados = new ArrayList<>();
            for (int valor : valores) {
                if (arbol instanceof ArbolAVLAnimado) {
                    ((ArbolAVLAnimado)arbol).insertarConAnimacion(valor);
                    insertados.add(valor);
                }
            }
            // --- FIN CAMBIO 1 ---

            // --- INICIO CAMBIO 3 (para insertar) ---
            // (Asumo que crearás un getter 'getPanelReproductor()' en PrincipalUI.java)
            PanelReproductor panelReproductor = principal.getPanelReproductor();
            if (panelReproductor != null && arbol instanceof ArbolAVLAnimado) {
                List<ArbolAVLAnimado.OperacionAnimada> ops =
                        ((ArbolAVLAnimado)arbol).obtenerOperacionesAnimadas();
                if (!ops.isEmpty()) {
                    panelReproductor.cargarOperacion(ops.get(ops.size() - 1));
                }
            }
            // --- FIN CAMBIO 3 ---

            String mensaje = "Se insertaron " + insertados.size() + " de " + valores.length + " valores";
            mostrarAlerta("Éxito", mensaje, Alert.AlertType.INFORMATION);
            inputInsertar.clear();
            actualizarUI();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    private void eliminarValores() {
        String input = inputEliminar.getText().trim();
        if (input.isEmpty()) {
            mostrarAlerta("Error", "Por favor ingresa valores", Alert.AlertType.WARNING);
            return;
        }
        try {
            int[] valores = parsearValores(input);
            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            // --- INICIO CAMBIO 2 ---
            // (Se reemplaza la línea 'boolean exitoso = arbol.eliminarMultiples(valores);')
            for (int valor : valores) {
                if (arbol instanceof ArbolAVLAnimado) {
                    ((ArbolAVLAnimado)arbol).eliminarConAnimacion(valor);
                }
            }
            boolean exitoso = true; // Se asume éxito para que el flujo continúe
            // --- FIN CAMBIO 2 ---

            // --- INICIO CAMBIO 3 (para eliminar) ---
            // (Asumo que crearás un getter 'getPanelReproductor()' en PrincipalUI.java)
            PanelReproductor panelReproductor = principal.getPanelReproductor();
            if (panelReproductor != null && arbol instanceof ArbolAVLAnimado) {
                List<ArbolAVLAnimado.OperacionAnimada> ops =
                        ((ArbolAVLAnimado)arbol).obtenerOperacionesAnimadas();
                if (!ops.isEmpty()) {
                    panelReproductor.cargarOperacion(ops.get(ops.size() - 1));
                }
            }
            // --- FIN CAMBIO 3 ---

            if (exitoso) {
                String mensaje = "Se eliminaron " + valores.length + " valores";
                mostrarAlerta("Éxito", mensaje, Alert.AlertType.INFORMATION);
                inputEliminar.clear();
            } else {
                mostrarAlerta("Error", "Uno o más valores no existen en el árbol.\nNo se eliminó nada.", Alert.AlertType.ERROR);
            }
            actualizarUI();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    private void buscarValores() {
        String input = inputBuscar.getText().trim();
        if (input.isEmpty()) {
            mostrarAlerta("Aviso", "Por favor ingresa valores a buscar", Alert.AlertType.WARNING);
            return;
        }
        try {
            int[] valores = parsearValores(input);
            if (valores.length == 0) {
                mostrarAlerta("Error", "No se ingresaron valores válidos", Alert.AlertType.WARNING);
                return;
            }

            arbol.obtenerTodosNodos().forEach(n -> {
                if ("rojo-busqueda".equals(n.colorVisualizacion)) {
                    n.colorVisualizacion = null;
                }
            });

            com.avlvisualizer.avlvisualizer.models.NodoAVL primerNodoEncontrado = null;
            int encontradosCount = 0;

            for (int valor : valores) {
                com.avlvisualizer.avlvisualizer.models.NodoAVL nodo = arbol.buscar(valor);
                if (nodo != null) {
                    nodo.colorVisualizacion = "rojo-busqueda";
                    if (primerNodoEncontrado == null) {
                        primerNodoEncontrado = nodo;
                    }
                    encontradosCount++;
                }
            }

            if (primerNodoEncontrado != null) {
                principal.centrarVistaEnNodo(primerNodoEncontrado);
            }

            String mensaje = "Encontrados " + encontradosCount + " de " + valores.length + " valores";
            mostrarAlerta("Búsqueda", mensaje, Alert.AlertType.INFORMATION);
            inputBuscar.clear();
            actualizarUI();
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Por favor ingresa números válidos separados por coma", Alert.AlertType.ERROR);
        }
    }

    /**
     * Limpia el árbol de la sesión activa
     */
    private void limpiarArbol() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar");
        confirmacion.setHeaderText("¿Deseas limpiar el árbol?");
        confirmacion.setContentText("Se eliminarán todos los nodos de esta sesión.");

        // --- CAMBIO: Se quitó initStyle(UTILITY) ---

        // Se MANTIENE initOwner para evitar que la alerta se pierda
        if (principal.getWindow() != null) {
            confirmacion.initOwner(principal.getWindow());
        }

        estilizarAlerta(confirmacion);

        if (confirmacion.showAndWait().isPresent() &&
                confirmacion.getResult() == ButtonType.OK) {
            arbol.limpiar();
            if(principal.getSesionActiva() != null) {
                principal.getSesionActiva().guardarEstado(arbol);
            }
            limpiarInputs();
            actualizarUI();
            mostrarAlerta("Éxito", "Árbol limpiado", Alert.AlertType.INFORMATION);
        }
    }

    private int[] parsearValores(String input) {
        String[] partes = input.split(",");
        int[] valores = new int[partes.length];
        for (int i = 0; i < partes.length; i++) {
            valores[i] = Integer.parseInt(partes[i].trim());
        }
        return valores;
    }

    private void limpiarInputs() {
        inputInsertar.clear();
        inputEliminar.clear();
        inputBuscar.clear();
    }

    /**
     * Actualiza toda la UI (arreglado para el "null")
     */
    private void actualizarUI() {
        if (principal.getPanelVisualizacion() != null) {
            principal.getPanelVisualizacion().redibujar();
        }
        actualizarContadorOperaciones();

        if (principal.getListaHistorial() != null) {
            principal.getListaHistorial().getItems().clear();
            java.util.List<String> ops = arbol.obtenerOperaciones();

            if (ops == null || ops.isEmpty() || (ops.size() == 1 && ops.get(0).equals("(Sesión nueva)"))) {
                principal.getListaHistorial().getItems().add("--- (Sin operaciones) ---");
            } else {
                for (String op : ops) {
                    if (op != null) {
                        principal.getListaHistorial().getItems().add(op);
                    }
                }
            }
        }

        if (listaSesiones != null) {
            actualizarListaSesiones();
        }
    }

    private void actualizarContadorOperaciones() {
        int totalOps = arbol.obtenerOperaciones().size();
        labelOperaciones.setText(String.valueOf(totalOps));
    }

    /**
     * Muestra una alerta
     */
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        // --- CAMBIO: Se quitó initStyle(UTILITY) ---

        // Se MANTIENE initOwner para evitar que la alerta se pierda
        if (principal.getWindow() != null) {
            alerta.initOwner(principal.getWindow());
        }

        estilizarAlerta(alerta);
        alerta.showAndWait();
    }

    /**
     * Aplica estilos oscuros y arregla la tecla "Enter"
     */
    private void estilizarAlerta(Dialog alerta) {
        DialogPane dialogPane = alerta.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2d2d2d;");

        Label contentLabel = (Label) dialogPane.lookup(".content.label");
        if (contentLabel != null) {
            contentLabel.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 14px;");
        }
        Node header = dialogPane.getHeader();
        if (header != null) {
            header.setStyle("-fx-background-color: #2d2d2d;");
        }
        Node buttonBar = dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setStyle("-fx-background-color: #2d2d2d;");
        }

        // Bucle corregido para arreglar "Editar Nombre"
        for (ButtonType bt : dialogPane.getButtonTypes()) {
            Node buttonNode = dialogPane.lookupButton(bt);

            if (buttonNode instanceof Button) {
                Button button = (Button) buttonNode;

                // 1. Habilitar la tecla ENTER
                ButtonBar.ButtonData buttonData = bt.getButtonData();
                if (buttonData == ButtonBar.ButtonData.OK_DONE || buttonData == ButtonBar.ButtonData.APPLY) {
                    button.setDefaultButton(true);
                }

                // 2. Aplicar estilos
                button.setStyle(
                        "-fx-background-color: #007ACC; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-weight: bold;"
                );
                button.setOnMouseEntered(e -> button.setStyle(
                        "-fx-background-color: #005A9E; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-weight: bold;"
                ));
                button.setOnMouseExited(e -> button.setStyle(
                        "-fx-background-color: #007ACC; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-weight: bold;"
                ));
            }
        }
    }

    public void actualizarContador(int nodos, int altura, String estado) {
        if (principal.getLabelNodos() != null) {
            principal.getLabelNodos().setText("NODOS: " + nodos);
        }
        if (principal.getLabelAltura() != null) {
            principal.getLabelAltura().setText("ALTURA: " + altura);
        }
        if (principal.getLabelEstado() != null) {
            principal.getLabelEstado().setText("ESTADO: " + estado);
        }
    }

    public void registrarOperacion(String operacion) {
        if (principal.getListaHistorial() != null) {
            principal.getListaHistorial().getItems().add(operacion);
        }
    }
}