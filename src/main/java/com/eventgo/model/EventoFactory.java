package com.eventgo.model;

import java.time.LocalDateTime;

// Crea el subtipo de Evento que corresponde a la categoría guardada en la base de datos
public final class EventoFactory {

    private EventoFactory() {
    }

    public static Evento crear(Categoria categoria, String nombre, String artista, LocalDateTime fecha,
                               String lugar, int precio, int capacidad, int cuposDisponibles) {
        return switch (categoria.getNombre()) {
            case "Música" -> new Concierto(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
            case "Teatro" -> new ObraTeatro(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
            case "Tecnología" -> new FeriaTecnologica(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
            case "Comedia" -> new EspectaculoComedia(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
            case "Deporte" -> new EventoDeportivo(categoria, nombre, artista, fecha, lugar, precio, capacidad, cuposDisponibles);
            default -> throw new IllegalArgumentException(
                    "No hay un tipo de evento definido para la categoría: " + categoria.getNombre());
        };
    }
}
