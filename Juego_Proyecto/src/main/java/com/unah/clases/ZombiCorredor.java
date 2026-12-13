package com.unah.clases;

public class ZombiCorredor extends Zombi {
    public ZombiCorredor(double x, double y) {
        super(x, y, 52, 63, "zombi_corredor", 108, 2);
    }
    @Override
    public int obtenerPuntos() { return 180; }
}
