package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class Sobreviviente extends ObjetoJuego {
    public static final int PUNTOS_RESCATE = 300;

    public Sobreviviente(double x, double y, int tipo) {
        super(x, y, 43, 58, tipo == 0 ? "civil_amarillo"
            : tipo == 1 ? "civil_mochila" : "civil_blanco");
    }

    public boolean estaCerca(Jugador jugador) {
        Rectangle zona = new Rectangle(getX() - 20, getY() - 20,
            getAncho() + 40, getAlto() + 40);
        return isActivo() && jugador.obtenerRectangulo().intersects(zona.getBoundsInLocal());
    }

    public void rescatar() { desactivar(); }

    @Override
    public void pintar(GraphicsContext g, double camara, double tiempo) {
        double y = getY() - camara + Escenario.HUD;
        double centro = getX() + getAncho() / 2;
        double pulso = Math.sin(tiempo * 3) * 2;
        g.save();
        g.setStroke(Color.web("#83e6bd"));
        g.setGlobalAlpha(.45);
        g.setLineWidth(2);
        g.strokeOval(getX() - 10 - pulso, y + 17 - pulso, 63 + pulso * 2, 42 + pulso * 2);
        g.setGlobalAlpha(1);
        g.drawImage(Recursos.obtener(getImagen()), getX(), y, getAncho(), getAlto());
        g.setFill(Color.web("#143d35"));
        g.fillRoundRect(centro - 30, y - 24 + pulso, 60, 19, 6, 6);
        g.setFill(Color.web("#b5f6d2"));
        g.setFont(Font.font("SansSerif", FontWeight.BOLD, 10));
        g.setTextAlign(TextAlignment.CENTER);
        g.fillText("AYUDA", centro, y - 10 + pulso);
        g.restore();
    }
}
