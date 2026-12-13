package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Item extends ObjetoJuego {
    public static final int BOTIQUIN = 0;
    public static final int SUMINISTROS = 1;
    public static final int DISPARO_DOBLE = 2;
    private final int tipo;
    public Item(double x, double y, int tipo) {
        super(x, y, 37, 37, tipo == BOTIQUIN ? "botiquin"
            : tipo == SUMINISTROS ? "suministros" : "disparo_doble");
        this.tipo = tipo;
    }
    public int getTipo() { return tipo; }
    public int obtenerPuntos() { return tipo == BOTIQUIN ? 75 : tipo == SUMINISTROS ? 150 : 50; }
    @Override
    public void pintar(GraphicsContext g, double camara, double tiempo) {
        double y = getY() - camara + Escenario.HUD;
        double pulso = 2 + Math.sin(tiempo * 3) * 2;
        g.setStroke(Color.web(tipo == BOTIQUIN ? "#6ce3ca"
            : tipo == SUMINISTROS ? "#ffcd70" : "#6ddfff"));
        g.setGlobalAlpha(0.35);
        g.setLineWidth(2);
        g.strokeOval(getX() - 6 - pulso, y - 6 - pulso, 49 + pulso * 2, 49 + pulso * 2);
        g.setGlobalAlpha(1);
        g.drawImage(Recursos.obtener(getImagen()), getX(), y + Math.sin(tiempo * 4) * 2, getAncho(), getAlto());
    }
}
