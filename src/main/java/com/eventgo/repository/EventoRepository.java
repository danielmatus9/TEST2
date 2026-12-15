package com.eventgo.repository;

import com.eventgo.dao.EventoDAO;
import com.eventgo.dao.PersistenciaException;
import com.eventgo.model.Evento;

import java.util.List;

// Punto único de acceso a los eventos. Trabaja con la interfaz EventoDAO, no con su implementación.
public class EventoRepository {

    private final EventoDAO dao;

    public EventoRepository(EventoDAO dao) {
        this.dao = dao;
    }

    public List<Evento> obtenerTodos() throws PersistenciaException {
        return dao.obtenerTodos();
    }

    public List<String> obtenerCategorias() throws PersistenciaException {
        return dao.obtenerCategorias();
    }
}
