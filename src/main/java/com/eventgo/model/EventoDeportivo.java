package com.eventgo.model;

import java.time.LocalDateTime;

// Deporte: se suma un seguro fijo por participante.
public class EventoDeportivo extends Evento {

    private static final int SEGURO_POR_ENTRADA = 500;

    public EventoDeportivo(Categoria categoria, String nombre, String artista, LocalDateTime fecha,
                           String lugar, int precio, int capacidad, int cuposDisponibles) {
        super(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
    }

    @Override
    public int calcularPrecioFinal(int cantidad) {
        return calcularSubtotal(cantidad) + SEGURO_POR_ENTRADA * cantidad;
    }

    @Override
    public String getDetalleTarifa() {
        return "Seguro de $500 por entrada";
    }
}
