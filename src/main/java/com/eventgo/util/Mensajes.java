package com.eventgo.util;

import javafx.scene.control.Label;

// Mensajes de éxito/error y chips de color para las etiquetas de la interfaz
public final class Mensajes {

    private Mensajes() {
    }

    public static void exito(Label etiqueta, String mensaje) {
        mostrar(etiqueta, mensaje, "#DCFCE7", "#86EFAC", "#166534");
    }

    public static void error(Label etiqueta, String mensaje) {
        mostrar(etiqueta, mensaje, "#FEE2E2", "#FCA5A5", "#991B1B");
    }

    public static void pintarChip(Label chip, boolean positivo) {
        if (positivo) {
            chip.setStyle("-fx-background-color: #DCFCE7; -fx-text-fill: #166534;");
        } else {
            chip.setStyle("-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;");
        }
    }

    private static void mostrar(Label etiqueta, String mensaje, String fondo, String borde, String texto) {
        etiqueta.setStyle("-fx-padding: 8 12 8 12; -fx-background-radius: 8; -fx-border-radius: 8;"
                + " -fx-background-color: " + fondo + "; -fx-border-color: " + borde
                + "; -fx-text-fill: " + texto + ";");
        etiqueta.setText(mensaje);
    }
}
