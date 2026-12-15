package com.eventgo;

import javafx.application.Application;
import javafx.stage.Stage;

// Clase de inicio de JavaFX: prepara la ventana y abre la pantalla principal
public class EventGoApp extends Application {

    @Override
    public void start(Stage stage) {
        Navegacion.iniciar(stage);
        stage.setTitle("EventGo — Reservas de eventos");
        Navegacion.irA("eventos.fxml");
        stage.show();
    }
}
