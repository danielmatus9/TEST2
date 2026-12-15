package com.eventgo.model;

import java.time.LocalDateTime;

// Tecnología: descuento por volumen (ideal para equipos).
public class FeriaTecnologica extends Evento {

    private static final int MINIMO_VOLUMEN = 5;
    private static final int PORCENTAJE_DESCUENTO = 20;

    public FeriaTecnologica(Categoria categoria, String nombre, String artista, LocalDateTime fecha,
                            String lugar, int precio, int capacidad, int cuposDisponibles) {
        super(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
    }

    @Override
    public int calcularPrecioFinal(int cantidad) {
        int subtotal = calcularSubtotal(cantidad);
        if (cantidad >= MINIMO_VOLUMEN) {
            return subtotal - subtotal * PORCENTAJE_DESCUENTO / 100;
        }
        return subtotal;
    }

    @Override
    public String getDetalleTarifa() {
        return "20% de descuento desde 5 entradas";
    }
}
