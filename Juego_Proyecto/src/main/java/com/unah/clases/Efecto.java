package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Efecto {
    private final double x;
    private final double y;
    private final int tipo;
    private double tiempo;
    public Efecto(double x, double y, boolean curacion) { this(x, y, curacion ? 1 : 0); }
    public Efecto(double x, double y, int tipo) { this.x = x; this.y = y; this.tipo = tipo; }
    public void actualizar(double dt) { tiempo += dt; }
    public boolean terminado() { return tiempo > 0.45; }
    public void pintar(GraphicsContext g, double camara) {
        g.save();
        g.setGlobalAlpha(Math.max(0, 1 - tiempo / 0.45));
        g.setFill(Color.web(tipo == 1 ? "#71e7c0" : tipo == 2 ? "#c4e889" : "#ffca75"));
        int cantidad = tipo == 2 ? 12 : 7;
        for (int i = 0; i < cantidad; i++) {
            double angulo = i * Math.PI * 2 / cantidad;
            double radio = tiempo * (tipo == 2 ? 115 : 80);
            double tamano = Math.max(1, 5 - tiempo * 8);
            g.fillOval(x + Math.cos(angulo) * radio, y - camara + Escenario.HUD
                + Math.sin(angulo) * radio, tamano, tamano);
        }
        g.restore();
    }
}
