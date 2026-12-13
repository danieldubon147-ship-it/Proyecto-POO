package com.unah.clases;

import javafx.scene.shape.Rectangle;

public class Animacion {
    private final String nombreAnimacion;
    private final Rectangle[] coordenadasImagenes;
    private final double duracion;
    private int frameActual;

    public Animacion(String nombre, Rectangle[] coordenadas, double duracion) {
        this.nombreAnimacion = nombre;
        this.coordenadasImagenes = coordenadas;
        this.duracion = duracion;
    }

    public Rectangle calcularFrame(double tiempo) {
        frameActual = (int) ((tiempo % (coordenadasImagenes.length * duracion)) / duracion);
        return coordenadasImagenes[frameActual];
    }

    public int getFrameActual() { return frameActual; }
    public String getNombreAnimacion() { return nombreAnimacion; }
}
