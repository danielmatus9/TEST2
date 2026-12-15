package com.eventgo.model;

import java.time.LocalDateTime;

// Teatro: descuento para grupos.
public class ObraTeatro extends Evento {

    private static final int MINIMO_GRUPO = 4;
    private static final int PORCENTAJE_DESCUENTO = 10;

    public ObraTeatro(Categoria categoria, String nombre, String artista, LocalDateTime fecha,
                      String lugar, int precio, int capacidad, int cuposDisponibles) {
        super(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
    }

    @Override
    public int calcularPrecioFinal(int cantidad) {
        int subtotal = calcularSubtotal(cantidad);
        if (cantidad >= MINIMO_GRUPO) {
            return subtotal - subtotal * PORCENTAJE_DESCUENTO / 100;
        }
        return subtotal;
    }

    @Override
    public String getDetalleTarifa() {
        return "10% de descuento desde 4 entradas";
    }
}
