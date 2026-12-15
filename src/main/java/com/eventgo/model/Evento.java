package com.eventgo.model;

import java.time.LocalDateTime;

// Clase base abstracta: define los datos comunes y deja a cada subtipo
// la regla de cálculo de su tarifa (polimorfismo).
public abstract class Evento implements Reservable {

    private int idEvento;
    private String nombre;
    private String artista;
    private Categoria categoria;
    private LocalDateTime fecha;
    private String lugar;
    private int precio;
    private int capacidad;
    private int cuposDisponibles;

    protected Evento(Categoria categoria, String nombre, String artista, LocalDateTime fecha,
                     String lugar, int precio, int capacidad, int cuposDisponibles) {
        setCategoria(categoria);
        setNombre(nombre);
        this.artista = artista;
        setFecha(fecha);
        setLugar(lugar);
        setPrecio(precio);
        setCapacidad(capacidad);
        setCuposDisponibles(cuposDisponibles);
    }

    // Cada subtipo redefine su forma de calcular el total de N entradas
    @Override
    public abstract int calcularPrecioFinal(int cantidad);

    // Texto corto que explica la regla de tarifa del subtipo
    public abstract String getDetalleTarifa();

    // Sobrecarga: precio final de una sola entrada
    public int calcularPrecioFinal() {
        return calcularPrecioFinal(1);
    }

    protected int calcularSubtotal(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad de entradas no puede ser negativa.");
        }
        return precio * cantidad;
    }

    public int getIdEvento() {
        return idEvento;
    }

    public void setIdEvento(int idEvento) {
        if (idEvento < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.idEvento = idEvento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del evento no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getArtista() {
        return artista;
    }

    public void setArtista(String artista) {
        this.artista = artista;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException("La categoría no puede estar vacía.");
        }
        this.categoria = categoria;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha del evento no puede estar vacía.");
        }
        this.fecha = fecha;
    }

    public String getLugar() {
        return lugar;
    }

    public void setLugar(String lugar) {
        if (lugar == null || lugar.isBlank()) {
            throw new IllegalArgumentException("El lugar no puede estar vacío.");
        }
        this.lugar = lugar.trim();
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        this.precio = precio;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que cero.");
        }
        this.capacidad = capacidad;
    }

    public int getCuposDisponibles() {
        return cuposDisponibles;
    }

    public void setCuposDisponibles(int cuposDisponibles) {
        if (cuposDisponibles < 0 || cuposDisponibles > capacidad) {
            throw new IllegalArgumentException("Los cupos deben estar entre 0 y la capacidad del evento.");
        }
        this.cuposDisponibles = cuposDisponibles;
    }

    public boolean isAgotado() {
        return cuposDisponibles == 0;
    }

    public boolean isRealizado() {
        return fecha.isBefore(LocalDateTime.now());
    }

    @Override
    public boolean isDisponible() {
        return !isAgotado() && !isRealizado();
    }

    @Override
    public String toString() {
        return nombre;
    }
}
