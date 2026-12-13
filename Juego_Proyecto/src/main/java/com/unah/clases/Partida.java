package com.unah.clases;

import java.util.ArrayList;
import java.util.Random;

public class Partida {
    public static final double DURACION_DISPARO_DOBLE = 8;
    private final Jugador jugador;
    private final Escenario escenario;
    private final ArrayList<Zombi> zombis = new ArrayList<Zombi>();
    private final ArrayList<Disparo> disparos = new ArrayList<Disparo>();
    private final ArrayList<Obstaculo> obstaculos = new ArrayList<Obstaculo>();
    private final ArrayList<Item> items = new ArrayList<Item>();
    private final ArrayList<Efecto> efectos = new ArrayList<Efecto>();
    private final ArrayList<TextoFlotante> textos = new ArrayList<TextoFlotante>();
    private final ArrayList<Sobreviviente> sobrevivientes = new ArrayList<Sobreviviente>();
    private final Random aleatorio;
    private final boolean[] tramosGenerados = new boolean[11];
    private final int[][] planRescates = {
        {208,3830,0},{610,3400,1},{208,2700,2},
        {610,2000,0},{208,1300,1},{610,600,2}
    };
    private final boolean[] rescatesGenerados = new boolean[planRescates.length];
    private final int[] alturasBonos = {4050,3000,2300,900};
    private final boolean[] bonosGenerados = new boolean[alturasBonos.length];
    private final int[][] planEnemigos = {
        {60,0,340},{230,0,530},{420,1,280},{590,0,520},{590,0,300},
        {810,2,430},{1030,1,250},{1210,0,390},{1210,0,540},{1390,1,330},
        {1570,2,510},{1780,0,260},{1780,1,490},{2010,2,350},{2210,1,550},
        {2400,0,280},{2400,0,490},{2640,2,420},{2850,1,270},{2850,1,540},
        {3080,0,320},{3270,2,460},{3460,1,280},{3650,0,530},{3820,2,400}
    };
    private EstadoPartida estado = EstadoPartida.EN_CURSO;
    private String motivo = "";
    private double camara = Escenario.ALTO - Escenario.VISTA;
    private final double inicioY = Escenario.ALTO - 110;
    private double distancia;
    private double tiempo;
    private double esperaDisparo;
    private double proteccion;
    private double fogonazo;
    private double avisoZona = 4;
    private double tiempoBloqueo;
    private double tiempoDisparoDoble;
    private int zonaAnterior;
    private int puntuacion;
    private int eliminados;
    private int recolectados;
    private int siguienteEnemigo;
    private int rescatados;

    public Partida() { this(System.nanoTime()); }
    public Partida(long semilla) {
        aleatorio = new Random(semilla);
        escenario = new Escenario();
        jugador = new Jugador((Escenario.ANCHO - Jugador.ANCHO) / 2, inicioY);
        generarObstaculos();
        generarRescatesYBonos();
    }
    public void actualizar(double dt, boolean arriba, boolean abajo,
                           boolean izquierda, boolean derecha, boolean disparar) {
        if (estado != EstadoPartida.EN_CURSO) { return; }
        dt = Math.max(0, Math.min(dt, .05));
        tiempo += dt;
        esperaDisparo = Math.max(0,esperaDisparo-dt);
        proteccion = Math.max(0,proteccion-dt);
        fogonazo = Math.max(0,fogonazo-dt);
        avisoZona = Math.max(0,avisoZona-dt);
        tiempoDisparoDoble = Math.max(0,tiempoDisparoDoble-dt);
        moverJugador(dt,arriba,abajo,izquierda,derecha);
        camara = Math.min(camara,Math.max(0,jugador.getY()-Escenario.VISTA*.56));
        distancia = Math.max(distancia,inicioY-jugador.getY());
        if (getZona() != zonaAnterior) { zonaAnterior = getZona(); avisoZona = 3.4; }
        generarObstaculos();generarEnemigos();generarRescatesYBonos();
        if (disparar && esperaDisparo <= 0) {
            crearDisparos();
            esperaDisparo = .15;fogonazo = .055;
        }
        jugador.actualizarAnimacion(dt);
        for (Disparo disparo : disparos) { disparo.mover(dt); }
        for (Zombi zombi : zombis) { zombi.actualizarAnimacion(dt);zombi.perseguir(jugador,obstaculos,dt); }
        for (Efecto efecto : efectos) { efecto.actualizar(dt); }
        for (TextoFlotante texto : textos) { texto.actualizar(dt); }
        verificarColisiones();limpiarObjetos();
        double centroX = jugador.getX()+jugador.getAncho()/2;
        if (estado == EstadoPartida.EN_CURSO && jugador.getY() < 112 && centroX > 338 && centroX < 526) {
            estado = EstadoPartida.VICTORIA;
            puntuacion += 1000+jugador.getVida()*200;
            motivo = "Atravesaste la ciudad y llegaste al Refugio Norte.";
        }
    }
    private void crearDisparos() {
        double x = jugador.getX()+jugador.getAncho()/2-2;
        double y = jugador.getY()-12;
        if (tiempoDisparoDoble > 0) {
            disparos.add(new Disparo(x-10,y));
            disparos.add(new Disparo(x+10,y));
        } else {
            disparos.add(new Disparo(x,y));
        }
    }
    private void generarRescatesYBonos() {
        for (int i=0;i<planRescates.length;i++) {
            if (!rescatesGenerados[i] && planRescates[i][1]>=camara-100) {
                sobrevivientes.add(new Sobreviviente(planRescates[i][0],planRescates[i][1],planRescates[i][2]));
                rescatesGenerados[i] = true;
            }
        }
        for (int i=0;i<alturasBonos.length;i++) {
            if (!bonosGenerados[i] && alturasBonos[i]>=camara-100) {
                items.add(new Item(Escenario.ANCHO/2-18,alturasBonos[i],Item.DISPARO_DOBLE));
                bonosGenerados[i] = true;
            }
        }
    }
    private void moverJugador(double dt, boolean arriba, boolean abajo, boolean izquierda, boolean derecha) {
        double anteriorX = jugador.getX(), anteriorY = jugador.getY();
        jugador.mover(dt,arriba,abajo,izquierda,derecha);
        double destinoX = Math.max(Escenario.LIMITE_IZQUIERDO+2,
            Math.min(Escenario.LIMITE_DERECHO-jugador.getAncho()-2,jugador.getX()));
        double destinoY = Math.max(0,Math.min(camara+Escenario.VISTA-jugador.getAlto(),jugador.getY()));
        boolean bloqueado = false;
        jugador.setY(anteriorY);jugador.setX(destinoX);
        if (ocupaObstaculo(jugador)) { jugador.setX(anteriorX);bloqueado = true; }
        jugador.setY(destinoY);
        if (ocupaObstaculo(jugador)) { jugador.setY(anteriorY);bloqueado = true; }
        jugador.setMoviendo(Math.abs(jugador.getX()-anteriorX)>.01 || Math.abs(jugador.getY()-anteriorY)>.01);
        tiempoBloqueo = bloqueado ? Math.min(1,tiempoBloqueo+dt) : Math.max(0,tiempoBloqueo-dt*3);
    }
    private void generarObstaculos() {
        for (int tramo = 0; tramo < tramosGenerados.length; tramo++) {
            double y = Escenario.ALTO-380-tramo*350;
            if (!tramosGenerados[tramo] && y >= camara-160) {
                int hueco = aleatorio.nextInt(4);
                int segundoHueco = tramo % 3 == 1 ? (hueco+1)%4 : -1;
                for (int carril = 0; carril < 4; carril++) {
                    if (carril != hueco && carril != segundoHueco) {
                        double x = Escenario.LIMITE_IZQUIERDO+carril*Escenario.CARRIL+7;
                        obstaculos.add(new Obstaculo(x,y,aleatorio.nextInt(3)));
                    }
                }
                int tipo = tramo % 3 == 0 ? Item.BOTIQUIN : Item.SUMINISTROS;
                items.add(new Item(Escenario.LIMITE_IZQUIERDO+hueco*Escenario.CARRIL+42,y+128,tipo));
                tramosGenerados[tramo] = true;
            }
        }
    }
    private void generarEnemigos() {
        while (siguienteEnemigo < planEnemigos.length && distancia >= planEnemigos[siguienteEnemigo][0]) {
            int tipo = planEnemigos[siguienteEnemigo][1];
            double y = Math.max(155,jugador.getY()-200);
            Zombi zombi = crearZombi(tipo,planEnemigos[siguienteEnemigo][2],y);
            for (int intento = 0; intento < 4 && ocupaObstaculo(zombi); intento++) {
                zombi.setX(Escenario.LIMITE_IZQUIERDO+intento*Escenario.CARRIL+(Escenario.CARRIL-zombi.getAncho())/2);
            }
            if (ocupaObstaculo(zombi)) { zombi.setY(y-100); }
            zombis.add(zombi);siguienteEnemigo++;
        }
    }
    private Zombi crearZombi(int tipo, double x, double y) {
        switch (tipo) {
            case 1: return new ZombiCorredor(x,y);
            case 2: return new ZombiTanque(x,y);
            default: return new ZombiComun(x,y);
        }
    }
    private boolean ocupaObstaculo(ObjetoJuego objeto) {
        for (Obstaculo obstaculo : obstaculos) { if (objeto.chocaCon(obstaculo)) { return true; } }
        return false;
    }
    private void verificarColisiones() {
        for (Disparo disparo : disparos) {
            if (!disparo.isActivo()) { continue; }
            for (Obstaculo obstaculo : obstaculos) {
                if (disparo.chocaCon(obstaculo)) {
                    disparo.desactivar();efectos.add(new Efecto(disparo.getX(),disparo.getY(),0));break;
                }
            }
            if (!disparo.isActivo()) { continue; }
            for (Zombi zombi : zombis) {
                if (disparo.chocaCon(zombi)) {
                    disparo.desactivar();zombi.recibirDanio(1);
                    efectos.add(new Efecto(disparo.getX(),disparo.getY(),0));
                    if (!zombi.isActivo()) {
                        puntuacion += zombi.obtenerPuntos();eliminados++;
                        efectos.add(new Efecto(zombi.getX()+zombi.getAncho()/2,zombi.getY()+25,2));
                        textos.add(new TextoFlotante(zombi.getX()+zombi.getAncho()/2,zombi.getY(),"+"+zombi.obtenerPuntos(),true));
                    }
                    break;
                }
            }
        }
        for (Zombi zombi : zombis) {
            if (jugador.chocaCon(zombi)) {
                zombi.desactivar();
                if (proteccion <= 0) {
                    jugador.recibirDanio();proteccion = 1.3;
                    efectos.add(new Efecto(jugador.getX()+27,jugador.getY()+30,0));
                    textos.add(new TextoFlotante(jugador.getX()+27,jugador.getY(),"-1 VIDA",false));
                    if (!jugador.isActivo()) {
                        estado = EstadoPartida.DERROTA;motivo = "Los infectados agotaron tus vidas. Volvé a intentarlo.";return;
                    }
                }
            }
        }
        for (Item item : items) {
            if (jugador.chocaCon(item)) {
                boolean curado = item.getTipo()==Item.BOTIQUIN && jugador.getVida()<jugador.getVidaMaxima();
                if (item.getTipo()==Item.BOTIQUIN) { jugador.curar(); }
                if (item.getTipo()==Item.DISPARO_DOBLE) {
                    tiempoDisparoDoble = DURACION_DISPARO_DOBLE;
                }
                puntuacion += item.obtenerPuntos();recolectados++;item.desactivar();
                efectos.add(new Efecto(item.getX()+18,item.getY()+18,1));
                textos.add(new TextoFlotante(item.getX()+18,item.getY(),
                    curado ? "+1 VIDA  +75" : item.getTipo()==Item.DISPARO_DOBLE
                        ? "DISPARO DOBLE  8s" : "+"+item.obtenerPuntos(),true));
            }
        }
        for (Sobreviviente sobreviviente : sobrevivientes) {
            if (sobreviviente.estaCerca(jugador)) {
                sobreviviente.rescatar();rescatados++;
                puntuacion += Sobreviviente.PUNTOS_RESCATE;
                efectos.add(new Efecto(sobreviviente.getX()+21,sobreviviente.getY()+29,1));
                textos.add(new TextoFlotante(sobreviviente.getX()+21,sobreviviente.getY(),
                    "+300  RESCATE",true));
            }
        }
    }
    private void limpiarObjetos() {
        for (int i=disparos.size()-1;i>=0;i--) {
            Disparo d=disparos.get(i);
            if (!d.isActivo() || d.getY()+d.getAlto()<camara-40) { disparos.remove(i); }
        }
        for (int i=zombis.size()-1;i>=0;i--) {
            Zombi z=zombis.get(i);
            if (!z.isActivo() || z.getY()>camara+Escenario.VISTA+120) { zombis.remove(i); }
        }
        for (int i=obstaculos.size()-1;i>=0;i--) {
            if (obstaculos.get(i).getY()>camara+Escenario.VISTA+100) { obstaculos.remove(i); }
        }
        for (int i=items.size()-1;i>=0;i--) {
            if (!items.get(i).isActivo() || items.get(i).getY()>camara+Escenario.VISTA+60) { items.remove(i); }
        }
        for (int i=efectos.size()-1;i>=0;i--) { if (efectos.get(i).terminado()) { efectos.remove(i); } }
        for (int i=textos.size()-1;i>=0;i--) { if (textos.get(i).terminado()) { textos.remove(i); } }
        for (int i=sobrevivientes.size()-1;i>=0;i--) {
            if (!sobrevivientes.get(i).isActivo()
                    || sobrevivientes.get(i).getY()>camara+Escenario.VISTA+60) {
                sobrevivientes.remove(i);
            }
        }
    }
    public Jugador getJugador() { return jugador; }
    public Escenario getEscenario() { return escenario; }
    public ArrayList<Zombi> getZombis() { return zombis; }
    public ArrayList<Disparo> getDisparos() { return disparos; }
    public ArrayList<Obstaculo> getObstaculos() { return obstaculos; }
    public ArrayList<Item> getItems() { return items; }
    public ArrayList<Efecto> getEfectos() { return efectos; }
    public ArrayList<TextoFlotante> getTextos() { return textos; }
    public ArrayList<Sobreviviente> getSobrevivientes() { return sobrevivientes; }
    public EstadoPartida getEstado() { return estado; }
    public String getMotivo() { return motivo; }
    public double getCamara() { return camara; }
    public double getTiempo() { return tiempo; }
    public double getDistancia() { return distancia; }
    public double getProteccion() { return proteccion; }
    public double getFogonazo() { return fogonazo; }
    public double getAvisoZona() { return avisoZona; }
    public double getTiempoBloqueo() { return tiempoBloqueo; }
    public double getTiempoDisparoDoble() { return tiempoDisparoDoble; }
    public int getRescatados() { return rescatados; }
    public int getTotalRescates() { return planRescates.length; }
    public int getPuntuacion() { return puntuacion; }
    public int getEliminados() { return eliminados; }
    public int getRecolectados() { return recolectados; }
    public int getZona() { return Math.min(2,(int)((Escenario.ALTO-inicioY+distancia)/(Escenario.ALTO/3))); }
    public String getNombreZona() {
        String[] nombres={"DISTRITO SUR","AVENIDA CENTRAL","PERÍMETRO NORTE"};return nombres[getZona()];
    }
    public int getAvance() {
        return estado==EstadoPartida.VICTORIA ? 100 : Math.min(100,(int)(distancia*100/(inicioY-110)));
    }
}
