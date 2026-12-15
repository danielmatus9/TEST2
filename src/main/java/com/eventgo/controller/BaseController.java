package com.eventgo.controller;

import com.eventgo.Navegacion;
import javafx.fxml.FXML;

// Menú lateral común a todas las pantallas
public abstract class BaseController {

    @FXML
    public void irEventos() {
        Navegacion.irA("eventos.fxml");
    }

    @FXML
    public void irNuevaReserva() {
        ReservaFormController formulario = Navegacion.irA("reserva.fxml");
        formulario.prepararNueva(null);
    }

    @FXML
    public void irAdministrar() {
        Navegacion.irA("administrar-reservas.fxml");
    }
}
