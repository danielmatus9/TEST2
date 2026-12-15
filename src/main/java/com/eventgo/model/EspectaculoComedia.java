package com.eventgo.model;

import java.time.LocalDateTime;

// Comedia: descuento pequeño al ir acompañado.
public class EspectaculoComedia extends Evento {

    private static final int MINIMO_ACOMPANADO = 2;
    private static final int PORCENTAJE_DESCUENTO = 5;

    public EspectaculoComedia(Categoria categoria, String nombre, String artista, LocalDateTime fecha,
                              String lugar, int precio, int capacidad, int cuposDisponibles) {
        super(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
    }

    @Override
    public int calcularPrecioFinal(int cantidad) {
        int subtotal = calcularSubtotal(cantidad);
        if (cantidad >= MINIMO_ACOMPANADO) {
            return subtotal - subtotal * PORCENTAJE_DESCUENTO / 100;
        }
        return subtotal;
    }

    @Override
    public String getDetalleTarifa() {
        return "5% de descuento desde 2 entradas";
    }
}
