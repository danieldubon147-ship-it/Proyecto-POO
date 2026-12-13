package com.unah.clases;

public class ZombiTanque extends Zombi {
    public ZombiTanque(double x, double y) {
        super(x, y, 78, 76, "zombi_tanque", 37, 4);
    }
    @Override
    public int obtenerPuntos() { return 300; }
}
