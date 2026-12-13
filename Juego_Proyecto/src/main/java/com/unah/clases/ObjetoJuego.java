package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public abstract class ObjetoJuego {
    private double x;
    private double y;
    private final double ancho;
    private final double alto;
    private final String imagen;
    private boolean activo = true;

    public ObjetoJuego(double x, double y, double ancho, double alto, String imagen) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.imagen = imagen;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getAncho() { return ancho; }
    public double getAlto() { return alto; }
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public String getImagen() { return imagen; }
    public boolean isActivo() { return activo; }
    public void desactivar() { activo = false; }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x + 5, y + 5, ancho - 10, alto - 10);
    }

    public boolean chocaCon(ObjetoJuego otro) {
        return isActivo() && otro.isActivo()
            && obtenerRectangulo().intersects(otro.obtenerRectangulo().getBoundsInLocal());
    }

    public void pintar(GraphicsContext g, double camara, double tiempo) {
        g.drawImage(Recursos.obtener(imagen), x, y - camara + Escenario.HUD, ancho, alto);
    }
}
