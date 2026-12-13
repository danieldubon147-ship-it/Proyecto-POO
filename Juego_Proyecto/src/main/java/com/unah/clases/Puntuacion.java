package com.unah.clases;

public class Puntuacion {
    private final String nombre;
    private final int puntos;
    public Puntuacion(String nombre, int puntos) { this.nombre = nombre; this.puntos = puntos; }
    public String getNombre() { return nombre; }
    public int getPuntos() { return puntos; }
}
