package com.unah.clases;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class GestorPuntuaciones {
    private final Path archivo;
    private final ArrayList<Puntuacion> puntuaciones = new ArrayList<Puntuacion>();
    private String error = "";

    public GestorPuntuaciones() { this(Paths.get("datos", "puntuaciones.txt")); }
    public GestorPuntuaciones(Path archivo) { this.archivo = archivo; cargar(); }

    public static boolean nombreValido(String nombre) {
        return nombre != null && nombre.trim().matches("[\\p{L}\\p{N} _.-]{1,20}");
    }

    private void cargar() {
        if (!Files.exists(archivo)) { return; }
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo.toFile(), java.nio.charset.StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] partes = linea.split("\\t", 2);
                if (partes.length != 2 || !nombreValido(partes[1])) { continue; }
                try {
                    int puntos = Integer.parseInt(partes[0]);
                    if (puntos >= 0) { puntuaciones.add(new Puntuacion(partes[1].trim(), puntos)); }
                } catch (NumberFormatException datoInvalido) { }
            }
            ordenarYLimitar();
        } catch (IOException problema) { error = "No se pudo leer el archivo de puntuaciones."; }
    }

    public boolean califica(int puntos) {
        return puntos >= 0 && (puntuaciones.size() < 10
            || puntos > puntuaciones.get(puntuaciones.size() - 1).getPuntos());
    }

    public boolean agregar(String nombre, int puntos) {
        if (!nombreValido(nombre) || !califica(puntos)) { return false; }
        ArrayList<Puntuacion> anteriores = new ArrayList<Puntuacion>(puntuaciones);
        puntuaciones.add(new Puntuacion(nombre.trim(), puntos));
        ordenarYLimitar();
        try {
            Path padre = archivo.toAbsolutePath().getParent();
            Files.createDirectories(padre);
            Path temporal = Files.createTempFile(padre, "puntuaciones-", ".tmp");
            try {
                try (BufferedWriter escritor = new BufferedWriter(new FileWriter(temporal.toFile(), java.nio.charset.StandardCharsets.UTF_8))) {
                    for (Puntuacion puntuacion : puntuaciones) {
                        escritor.write(puntuacion.getPuntos() + "\t" + puntuacion.getNombre());
                        escritor.newLine();
                    }
                }
                Files.move(temporal, archivo.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING);
            } finally { Files.deleteIfExists(temporal); }
            error = "";
            return true;
        } catch (IOException problema) {
            puntuaciones.clear();
            puntuaciones.addAll(anteriores);
            error = "No se pudo guardar la puntuacion. Revisa los permisos de la carpeta datos.";
            return false;
        }
    }

    private void ordenarYLimitar() {
        for (int i = 1; i < puntuaciones.size(); i++) {
            Puntuacion actual = puntuaciones.get(i);
            int j = i - 1;
            while (j >= 0 && puntuaciones.get(j).getPuntos() < actual.getPuntos()) {
                puntuaciones.set(j + 1, puntuaciones.get(j));
                j--;
            }
            puntuaciones.set(j + 1, actual);
        }
        while (puntuaciones.size() > 10) { puntuaciones.remove(puntuaciones.size() - 1); }
    }

    public ArrayList<Puntuacion> getPuntuaciones() { return new ArrayList<Puntuacion>(puntuaciones); }
    public String getError() { return error; }
}
