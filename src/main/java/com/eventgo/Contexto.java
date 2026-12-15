package com.eventgo;

import com.eventgo.dao.EventoDAOMySQL;
import com.eventgo.dao.ReservaDAOMySQL;
import com.eventgo.repository.EventoRepository;
import com.eventgo.repository.ReservaRepository;

// Único lugar donde se elige la implementación concreta de los DAO y se inyecta en los Repository.
// Los controladores piden aquí su Repository y nunca ven una clase MySQL.
public final class Contexto {

    private static final EventoRepository EVENTOS = new EventoRepository(new EventoDAOMySQL());
    private static final ReservaRepository RESERVAS = new ReservaRepository(new ReservaDAOMySQL());

    private Contexto() {
    }

    public static EventoRepository eventos() {
        return EVENTOS;
    }

    public static ReservaRepository reservas() {
        return RESERVAS;
    }
}
