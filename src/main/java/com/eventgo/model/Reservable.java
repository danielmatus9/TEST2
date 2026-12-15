package com.eventgo.model;

// Contrato de todo lo que se puede reservar: cada tipo de evento define su propia tarifa.
public interface Reservable {

    boolean isDisponible();

    int calcularPrecioFinal(int cantidad);
}
