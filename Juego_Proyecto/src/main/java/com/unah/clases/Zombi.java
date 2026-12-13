package com.unah.clases;

import java.util.ArrayList;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Zombi extends Personaje {
    public Zombi(double x, double y, double ancho, double alto, String imagen,
                 double velocidad, int vida) {
        super(x, y, ancho, alto, imagen, velocidad, vida);
    }

    public void perseguir(Jugador jugador, ArrayList<Obstaculo> obstaculos, double dt) {
        double dx = jugador.getX() + jugador.getAncho() / 2 - getX() - getAncho() / 2;
        double dy = jugador.getY() + jugador.getAlto() / 2 - getY() - getAlto() / 2;
        double distancia = Math.sqrt(dx * dx + dy * dy);
        setMoviendo(distancia > 1);
        setRotacion(Math.toDegrees(Math.atan2(-dx, dy)));
        if (distancia > 1) {
            double paso = Math.min(getVelocidad() * dt, distancia);
            double anterior = getX();
            setX(getX() + dx / distancia * paso);
            if (bloqueado(obstaculos)) { setX(anterior); }
            anterior = getY();
            setY(getY() + dy / distancia * paso);
            if (bloqueado(obstaculos)) { setY(anterior); }
        }
    }

    private boolean bloqueado(ArrayList<Obstaculo> obstaculos) {
        for (Obstaculo obstaculo : obstaculos) {
            if (chocaCon(obstaculo)) { return true; }
        }
        return false;
    }

    @Override
    public void pintar(GraphicsContext g, double camara, double tiempo) {
        super.pintar(g, camara, tiempo);
        if (getVidaMaxima() > 1) {
            double y = getY() - camara + Escenario.HUD + getAlto() + 2;
            g.setFill(Color.web("#242b29"));
            g.fillRect(getX(), y, getAncho(), 3);
            g.setFill(Color.web("#f6ae65"));
            g.fillRect(getX(), y, getAncho() * getVida() / getVidaMaxima(), 3);
        }
    }

    public abstract int obtenerPuntos();
}
