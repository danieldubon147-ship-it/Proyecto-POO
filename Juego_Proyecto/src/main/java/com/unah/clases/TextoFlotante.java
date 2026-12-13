package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class TextoFlotante {
    private final double x;
    private final double y;
    private final String texto;
    private final boolean positivo;
    private double tiempo;
    public TextoFlotante(double x, double y, String texto, boolean positivo) {
        this.x = x; this.y = y; this.texto = texto; this.positivo = positivo;
    }
    public void actualizar(double dt) { tiempo += dt; }
    public boolean terminado() { return tiempo > 1.0; }
    public void pintar(GraphicsContext g, double camara) {
        g.save();
        g.setGlobalAlpha(Math.min(1, (1.0 - tiempo) * 3));
        g.setFont(Font.font("SansSerif", FontWeight.BOLD, 17));
        g.setTextAlign(TextAlignment.CENTER);
        g.setStroke(Color.web("#162529"));
        g.setLineWidth(3);
        g.strokeText(texto, x, y - camara + Escenario.HUD - tiempo * 42);
        g.setFill(Color.web(positivo ? "#8defbd" : "#ffb86b"));
        g.fillText(texto, x, y - camara + Escenario.HUD - tiempo * 42);
        g.restore();
    }
}
