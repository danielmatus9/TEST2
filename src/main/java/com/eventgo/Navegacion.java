package com.eventgo;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// Cambia de pantalla y devuelve el controlador de la vista abierta,
// para que quien navega pueda pasarle datos (sin variables globales).
public final class Navegacion {

    private static Stage ventana;

    private Navegacion() {
    }

    public static void iniciar(Stage stage) {
        ventana = stage;
    }

    public static Stage getVentana() {
        return ventana;
    }

    public static <T> T irA(String vista) {
        try {
            FXMLLoader loader = new FXMLLoader(Navegacion.class.getResource("/view/" + vista));
            Scene scene = new Scene(loader.load());
            ventana.setScene(scene);
            return loader.getController();
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo abrir la pantalla " + vista + ": " + e.getMessage(), e);
        }
    }
}
