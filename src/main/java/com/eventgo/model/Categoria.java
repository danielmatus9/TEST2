package com.eventgo.model;

public class Categoria {

    private int idCategoria;
    private String nombre;

    public Categoria(int idCategoria, String nombre) {
        setIdCategoria(idCategoria);
        setNombre(nombre);
    }

    public int getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(int idCategoria) {
        if (idCategoria < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
