package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Disparo extends ObjetoJuego {
    public Disparo(double x, double y) { super(x, y, 4, 13, ""); }
    public void mover(double dt) { setY(getY() - 610 * dt); }
    @Override
    public Rectangle obtenerRectangulo() {
        return new Rectangle(getX(), getY(), getAncho(), getAlto());
    }
    @Override
    public void pintar(GraphicsContext g, double camara, double tiempo) {
        double y = getY() - camara + Escenario.HUD;
        g.setFill(Color.web("#f4b452"));
        g.fillRoundRect(getX() - 1, y - 1, 6, 15, 3, 3);
        g.setFill(Color.web("#fff6cd"));
        g.fillRect(getX(), y, 4, 9);
    }
}
