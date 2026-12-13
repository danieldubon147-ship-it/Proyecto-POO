package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public abstract class Personaje extends ObjetoJuego {
    private final double velocidad;
    private final int vidaMaxima;
    private int vida;
    private boolean moviendo;
    private double rotacion;
    private double golpe;
    private final Animacion animacion;
    public Personaje(double x, double y, double ancho, double alto,
                     String imagen, double velocidad, int vida) {
        super(x, y, ancho, alto, imagen);
        this.velocidad = velocidad;
        this.vida = vida;
        this.vidaMaxima = vida;
        animacion = new Animacion("caminar", new Rectangle[] {
            new Rectangle(0, 0, 1, 1), new Rectangle(-1, -1, 1, 1),
            new Rectangle(0, 0, 1, 1), new Rectangle(1, -1, 1, 1)
        }, 0.10);
    }
    public double getVelocidad() { return velocidad; }
    public int getVida() { return vida; }
    public int getVidaMaxima() { return vidaMaxima; }
    public boolean isMoviendo() { return moviendo; }
    public void setMoviendo(boolean moviendo) { this.moviendo = moviendo; }
    public void setRotacion(double rotacion) { this.rotacion = rotacion; }
    public void actualizarAnimacion(double dt) { golpe = Math.max(0, golpe - dt); }
    public void recibirDanio() { recibirDanio(1); }
    public void recibirDanio(int cantidad) {
        vida = Math.max(0, vida - Math.max(0, cantidad));
        golpe = 0.11;
        if (vida == 0) { desactivar(); }
    }
    public void curar() { vida = Math.min(vidaMaxima, vida + 1); }
    @Override
    public Rectangle obtenerRectangulo() {
        return new Rectangle(getX() + 10, getY() + 12, getAncho() - 20, getAlto() - 22);
    }
    @Override
    public void pintar(GraphicsContext g, double camara, double tiempo) {
        Rectangle frame = animacion.calcularFrame(tiempo);
        double paso = moviendo ? frame.getX() : 0;
        double y = getY() - camara + Escenario.HUD;
        g.setFill(Color.color(0, 0, 0, 0.3));
        g.fillOval(getX() + 3, y + getAlto() - 12, getAncho() - 6, 13);
        g.save();
        g.translate(getX() + getAncho() / 2, y + getAlto() / 2);
        g.rotate(rotacion + paso * 2.5);
        if (golpe > 0) { g.setGlobalAlpha(0.55); }
        g.drawImage(Recursos.obtener(getImagen()), -getAncho() / 2 + paso,
            -getAlto() / 2 - Math.abs(paso) * 1.5, getAncho(), getAlto());
        g.restore();
    }
}
