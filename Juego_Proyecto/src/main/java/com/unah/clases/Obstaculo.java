package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Obstaculo extends ObjetoJuego {
    private final int tipo;
    public Obstaculo(double x, double y, int tipo) {
        super(x, y, 106, 68, tipo == 0 ? "auto" : tipo == 1 ? "escombros" : "barricada");
        this.tipo = tipo;
    }
    public int getTipo() { return tipo; }
    @Override
    public Rectangle obtenerRectangulo() {
        return new Rectangle(getX() + 4, getY() + 11, getAncho() - 8, getAlto() - 21);
    }
    @Override
    public void pintar(GraphicsContext g, double camara, double tiempo) {
        double y = getY() - camara + Escenario.HUD;
        g.setFill(Color.color(0, 0, 0, 0.24));
        g.fillRoundRect(getX() + 2, y + 10, getAncho(), getAlto() - 5, 9, 9);
        super.pintar(g, camara, tiempo);
    }
}
