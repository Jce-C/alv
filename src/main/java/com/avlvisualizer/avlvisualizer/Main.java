package com.avlvisualizer.avlvisualizer;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import com.avlvisualizer.avlvisualizer.ui.PrincipalUI;

// --- Imports para Persistencia ---
import com.avlvisualizer.avlvisualizer.models.SesionArbol;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.List;
// --- Fin Imports ---

import javafx.stage.StageStyle; // <-- IMPORTANTE
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
// (Ya no se necesitan los imports de ChangeListener)


public class Main extends Application {

    private PrincipalUI principalUI;
    private static final String SAVE_FILE = "avl_sessions.dat";
    // (Ya no se necesita la variable 'stage')


    @Override
    public void start(Stage stage) {
        try {
            // --- CAMBIO: El constructor ya no necesita el 'stage' ---
            this.principalUI = new PrincipalUI();
            BorderPane root = principalUI.crearUI();

            // Crear la escena
            Scene scene = new Scene(root, 1400, 900);

            // Filtro de eventos de teclado (Zoom)
            scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (principalUI.getPanelVisualizacion() != null && principalUI.getPanelVisualizacion().getPane() != null) {
                    Pane canvasPane = principalUI.getPanelVisualizacion().getPane();
                    if (event.isControlDown()) {
                        double zoomFactor = 1.10;
                        if (event.getCode() == KeyCode.UP) {
                            canvasPane.setScaleX(canvasPane.getScaleX() * zoomFactor);
                            canvasPane.setScaleY(canvasPane.getScaleY() * zoomFactor);
                            event.consume();
                        } else if (event.getCode() == KeyCode.DOWN) {
                            zoomFactor = 1 / 1.10;
                            canvasPane.setScaleX(canvasPane.getScaleX() * zoomFactor);
                            canvasPane.setScaleY(canvasPane.getScaleY() * zoomFactor);
                            event.consume();
                        }
                    }
                }
            });


            // Configurar la ventana
            stage.setTitle("Visualizador de Árboles AVL");
            stage.setScene(scene);

            // --- CAMBIO MODO VENTANA (VUELTA AL ORIGINAL) ---
            stage.initStyle(StageStyle.UNDECORATED); // Quita los bordes de Windows
            stage.setMaximized(true); // Maximiza para simular pantalla completa
            // --- FIN CAMBIO ---

            // (Se quitó el listener de 'fullScreenProperty')

            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Guarda las sesiones al cerrar (Esto está perfecto)
     */
    @Override
    public void stop() {
        if (principalUI != null) {
            List<SesionArbol> sesiones = principalUI.getSesiones();
            if (sesiones != null) {
                try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
                    oos.writeObject(sesiones);
                    System.out.println("Sesiones guardadas exitosamente en " + SAVE_FILE);
                } catch (IOException e) {
                    System.out.println("Error al guardar sesiones: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}