package com.unah.clases;

public class Jugador extends Personaje {
    public static final double ANCHO = 54;
    public static final double ALTO = 68;
    public Jugador(double x, double y) {
        super(x, y, ANCHO, ALTO, "jugador", 220, 3);
    }
    public void mover(double dt, boolean arriba, boolean abajo,
                      boolean izquierda, boolean derecha) {
        double dx = (derecha ? 1 : 0) - (izquierda ? 1 : 0);
        double dy = (abajo ? 1 : 0) - (arriba ? 1 : 0);
        double longitud = Math.sqrt(dx * dx + dy * dy);
        setMoviendo(longitud > 0);
        if (longitud > 0) {
            setX(getX() + dx / longitud * getVelocidad() * dt);
            setY(getY() + dy / longitud * getVelocidad() * dt);
        }
    }
}
