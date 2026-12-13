package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class Escenario {
    public static final int TILE = 48;
    public static final int COLUMNAS = 18;
    public static final int FILAS = 90;
    public static final int ANCHO = COLUMNAS * TILE;
    public static final int ALTO_VENTANA = 648;
    public static final int HUD = 70;
    public static final int VISTA = ALTO_VENTANA - HUD;
    public static final int ALTO = FILAS * TILE;
    public static final int LIMITE_IZQUIERDO = 192;
    public static final int LIMITE_DERECHO = 672;
    public static final int CARRIL = 120;
    private final int[][] mapa = new int[FILAS][COLUMNAS];
    private final Tile[][] tiles = new Tile[FILAS][COLUMNAS];

    public Escenario() {
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                boolean cruce = fila % 15 >= 3 && fila % 15 <= 5;
                int tipo;
                if (cruce) { tipo = 0; }
                else if (columna >= 5 && columna <= 12) { tipo = 0; }
                else if (columna == 4 || columna == 13) { tipo = 1; }
                else { tipo = fila < 30 || fila >= 60 ? 3 : 2; }
                if (fila < 4 && columna >= 4 && columna <= 13) { tipo = 3; }
                mapa[fila][columna] = tipo;
                tiles[fila][columna] = new Tile(tipo, columna, fila);
            }
        }
    }
    public int[][] getMapa() { return mapa; }
    public void pintar(GraphicsContext g, double camara) { pintar(g, camara, 0); }
    public void pintar(GraphicsContext g, double camara, double tiempo) {
        int primera = Math.max(0, (int) (camara / TILE));
        int ultima = Math.min(FILAS - 1, (int) ((camara + VISTA) / TILE) + 1);
        for (int fila = primera; fila <= ultima; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) { tiles[fila][columna].pintar(g, camara); }
        }
        pintarMarcas(g, camara, primera, ultima);
        pintarEdificios(g, camara, tiempo);
        pintarFaroles(g, camara, tiempo);
        pintarDetalles(g, camara);
        if (camara < 300) { pintarRefugio(g, camara, tiempo); }
    }
    private void pintarMarcas(GraphicsContext g, double camara, int primera, int ultima) {
        for (int fila = primera; fila <= ultima; fila++) {
            double y = fila * TILE - camara + HUD;
            if (fila % 15 == 3 || fila % 15 == 5) {
                g.setFill(Color.web("#d3d6c9"));
                for (int raya = 0; raya < 10; raya++) { g.fillRect(250 + raya * 37, y + 12, 23, 28); }
                g.setFill(Color.web("#e0b869"));
                g.fillRect(237, y + 4, 3, 43);
                g.fillRect(624, y + 4, 3, 43);
            } else if (fila % 15 < 3 || fila % 15 > 5) {
                g.setStroke(Color.web("#aab3a8"));
                g.setLineWidth(2);
                g.strokeLine(240, y, 240, y + TILE);
                g.strokeLine(624, y, 624, y + TILE);
            }
            if (fila % 15 == 8) {
                g.save();g.setGlobalAlpha(.5);g.setFill(Color.web("#d4ddd4"));
                g.fillPolygon(new double[]{418,432,446},new double[]{y+30,y+12,y+30},3);
                g.fillRect(427,y+29,10,15);g.restore();
            }
            if (fila % 10 == 0) {
                g.setFill(Color.web("#283331"));
                g.fillOval(202, y + 18, 22, 22);g.fillOval(644,y+18,22,22);
                g.setStroke(Color.web("#59625b"));g.setLineWidth(1);
                g.strokeOval(202,y+18,22,22);g.strokeOval(644,y+18,22,22);
            }
        }
    }
    private void pintarEdificios(GraphicsContext g, double camara, double tiempo) {
        for (int bloque = 0; bloque < 9; bloque++) {
            double mundoY = bloque * 480 + 300;
            double y = mundoY - camara + HUD;
            if (y < HUD - 330 || y > ALTO_VENTANA + 80) { continue; }
            int zona = mundoY < 1440 ? 2 : mundoY < 2880 ? 1 : 0;
            if (zona == 1) {
                g.setFill(Color.web("#33443b"));
                g.fillRoundRect(8,y-12,166,218,14,14);g.fillRoundRect(690,y+55,166,218,14,14);
                g.drawImage(Recursos.obtener("arbol"), 17,y-15,112,112);
                g.drawImage(Recursos.obtener("arbol"), 61,y+91,108,108);
                g.drawImage(Recursos.obtener("arbol"), 700,y+60,120,120);
                g.drawImage(Recursos.obtener("tienda"), 693,y-115,160,110);
            } else {
                String izquierda = zona == 2 ? "edificio" : "tienda";
                String derecha = bloque % 2 == 0 ? "tienda" : "edificio";
                g.setFill(Color.color(0,0,0,.26));
                g.fillRoundRect(5,y+10,170,156,5,5);g.fillRoundRect(692,y+100,170,155,5,5);
                g.drawImage(Recursos.obtener(izquierda),3,y,170,151);
                g.drawImage(Recursos.obtener(derecha),691,y+86,170,151);
                g.drawImage(Recursos.obtener("arbol"),15,y+178,84,84);
                g.drawImage(Recursos.obtener("arbol"),761,y-45,92,92);
            }
            g.setFill(Color.web("#b99e68"));
            g.fillRoundRect(165,y+200,13,45,3,3);g.fillRoundRect(687,y+8,13,45,3,3);
            g.setFill(Color.web("#2f4240"));
            g.fillRoundRect(174,y+271,15,22,3,3);g.fillRoundRect(677,y+207,15,22,3,3);
        }
    }
    private void pintarFaroles(GraphicsContext g, double camara, double tiempo) {
        for (int fila = 2; fila < FILAS; fila += 8) {
            double y = fila * TILE - camara + HUD;
            if (y < HUD - 100 || y > ALTO_VENTANA + 100) { continue; }
            for (int lado = 0; lado < 2; lado++) {
                double x = lado == 0 ? 181 : 683;
                g.setFill(new RadialGradient(0,0,x,y,72,false,CycleMethod.NO_CYCLE,
                    new Stop(0,Color.color(1,.73,.32,.11)),new Stop(1,Color.TRANSPARENT)));
                g.fillOval(x-72,y-72,144,144);
                g.setFill(Color.web("#17282a"));g.fillRoundRect(x-4,y-24,8,45,3,3);
                g.setFill(Color.web("#ffd08b"));g.fillRoundRect(x-9,y-20,18,9,3,3);
            }
        }
    }
    private void pintarDetalles(GraphicsContext g, double camara) {
        for (int i = 0; i < 95; i++) {
            double y = (i * 137 + 87) % ALTO - camara + HUD;
            if (y < HUD || y > ALTO_VENTANA) { continue; }
            double x = LIMITE_IZQUIERDO + (i * 83 + 16) % 466;
            g.save();g.setGlobalAlpha(.28);
            g.setFill(Color.web(i % 3 == 0 ? "#c7c2a6" : "#61725b"));
            g.fillRect(x,y,3+i%3,2+i%2);g.restore();
        }
    }
    private void pintarRefugio(GraphicsContext g, double camara, double tiempo) {
        double y = 34 - camara + HUD;
        g.setFill(Color.web("#273b3b"));g.fillRoundRect(200,y,464,60,6,6);
        g.setFill(Color.web("#152d2e"));g.fillRect(201,y+69,462,30);
        g.setFill(Color.web("#d8eee1"));g.setFont(Font.font("SansSerif",FontWeight.BOLD,24));
        g.setTextAlign(TextAlignment.CENTER);g.fillText("REFUGIO NORTE",ANCHO/2,y+37);
        g.setFill(Color.web("#55d5b0"));g.fillRoundRect(338,y+86,188,58,7,7);
        g.setFill(Color.web("#142b2d"));g.setFont(Font.font("SansSerif",FontWeight.BOLD,13));
        g.fillText("ZONA SEGURA",ANCHO/2,y+111);
        g.setFont(Font.font("SansSerif",11));g.fillText("AVANZÁ HASTA AQUÍ",ANCHO/2,y+132);
        g.setFill(Color.web("#9ef3c3"));
        g.fillOval(213,y+20,10,10);g.fillOval(641,y+20,10,10);
        g.setTextAlign(TextAlignment.LEFT);
    }
}
