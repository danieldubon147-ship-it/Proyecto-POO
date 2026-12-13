package com.unah.clases;

public class ZombiComun extends Zombi {
    public ZombiComun(double x, double y) {
        super(x, y, 58, 64, "zombi_comun", 51, 1);
    }
    @Override
    public int obtenerPuntos() { return 100; }
}
