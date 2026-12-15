package com.eventgo.model;

import java.time.LocalDateTime;

// Música: se agrega un cargo por servicio al subtotal.
public class Concierto extends Evento {

    private static final int PORCENTAJE_SERVICIO = 10;

    public Concierto(Categoria categoria, String nombre, String artista, LocalDateTime fecha,
                     String lugar, int precio, int capacidad, int cuposDisponibles) {
        super(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
    }

    @Override
    public int calcularPrecioFinal(int cantidad) {
        int subtotal = calcularSubtotal(cantidad);
        return subtotal + subtotal * PORCENTAJE_SERVICIO / 100;
    }

    @Override
    public String getDetalleTarifa() {
        return "Cargo por servicio de 10%";
    }
}
