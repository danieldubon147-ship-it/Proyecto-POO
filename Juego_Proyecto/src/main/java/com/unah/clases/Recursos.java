package com.unah.clases;

import java.io.InputStream;
import java.util.HashMap;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;

public class Recursos {
    private static final HashMap<String, Image> imagenes = new HashMap<String, Image>();
    public static HashMap<String, Image> getImagenes() { return imagenes; }
    public static Image obtener(String nombre) {
        Image imagen = imagenes.get(nombre);
        if (imagen == null) { throw new IllegalArgumentException("Imagen no encontrada: " + nombre); }
        return imagen;
    }
    public static void cargar() {
        if (!imagenes.isEmpty()) { return; }
        try (InputStream portada = Recursos.class.getResourceAsStream("/com/unah/imagenes/portada.png")) {
            if (portada == null) { throw new IllegalStateException("Falta la portada"); }
            imagenes.put("portada", new Image(portada));
        } catch (java.io.IOException error) { throw new IllegalStateException(error); }
        cargarAtlas("personajes.png", new String[] {
            "jugador", "zombi_comun", "zombi_corredor", "zombi_tanque"
        }, true);
        cargarAtlas("terrenos.png", new String[] {
            "asfalto", "acera", "cesped", "concreto"
        }, false);
        cargarAtlas("ciudad.png", new String[] {"tienda", "edificio", "arbol", "barricada"}, true);
        cargarAtlas("objetos.png", new String[] {
            "auto", "escombros", "botiquin", "suministros"
        }, true);
        cargarAtlas("rescates.png", new String[] {
            "civil_amarillo", "civil_mochila", "disparo_doble", "civil_blanco"
        }, true);
    }
    private static void cargarAtlas(String archivo, String[] nombres, boolean recortar) {
        InputStream entrada = Recursos.class.getResourceAsStream("/com/unah/imagenes/" + archivo);
        if (entrada == null) { throw new IllegalStateException("Falta la imagen: " + archivo); }
        Image atlas = new Image(entrada);
        if (atlas.isError()) { throw new IllegalStateException("Imagen no valida: " + archivo); }
        int ancho = (int) atlas.getWidth() / 2;
        int alto = (int) atlas.getHeight() / 2;
        for (int i = 0; i < nombres.length; i++) {
            int x = i % 2 * ancho;
            int y = i / 2 * alto;
            imagenes.put(nombres[i], extraer(atlas, x, y, ancho, alto, recortar));
        }
        try { entrada.close(); } catch (java.io.IOException error) { }
    }
    private static Image extraer(Image atlas, int x, int y, int ancho, int alto, boolean recortar) {
        PixelReader lector = atlas.getPixelReader();
        int minX = ancho - 1, minY = alto - 1, maxX = 0, maxY = 0;
        if (recortar) {
            for (int fila = 0; fila < alto; fila++) {
                for (int columna = 0; columna < ancho; columna++) {
                    if ((lector.getArgb(x + columna, y + fila) >>> 24) > 128) {
                        minX = Math.min(minX, columna);
                        maxX = Math.max(maxX, columna);
                        minY = Math.min(minY, fila);
                        maxY = Math.max(maxY, fila);
                    }
                }
            }
        } else {
            minX = 0; minY = 0; maxX = ancho - 1; maxY = alto - 1;
        }
        if (maxX < minX || maxY < minY) { throw new IllegalStateException("Sprite vacio"); }
        return new WritableImage(lector, x + minX, y + minY, maxX - minX + 1, maxY - minY + 1);
    }
}
