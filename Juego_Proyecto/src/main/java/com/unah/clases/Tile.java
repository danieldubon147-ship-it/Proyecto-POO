package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Tile {
    private final int tipo;
    private final int columna;
    private final int fila;
    public Tile(int tipo, int columna, int fila) {
        this.tipo = tipo; this.columna = columna; this.fila = fila;
    }
    public void pintar(GraphicsContext g, double camara) {
        String[] nombres = {"asfalto", "acera", "cesped", "concreto"};
        double x = columna * Escenario.TILE;
        double y = fila * Escenario.TILE - camara + Escenario.HUD;
        g.drawImage(Recursos.obtener(nombres[tipo]),x,y,Escenario.TILE+.4,Escenario.TILE+.4);
        if (tipo == 0 && columna == 8 && fila % 3 != 0 && (fila % 15 < 3 || fila % 15 > 5)) {
            g.setFill(Color.web("#d7bd7b"));g.fillRect(x+45,y+9,3,29);
        }
    }
}
