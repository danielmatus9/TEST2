package com.eventgo;

import javafx.application.Application;

// Va separada de EventGoApp porque Java no deja ejecutar directamente una clase que hereda de Application
public class Main {

    public static void main(String[] args) {
        Application.launch(EventGoApp.class, args);
    }
}
