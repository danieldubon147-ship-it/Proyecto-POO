package com.unah;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import com.unah.clases.*;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

public class App extends Application {
    public static final int ANCHO = Escenario.ANCHO;
    public static final int ALTO = Escenario.ALTO_VENTANA;
    public static boolean derecha, izquierda, arriba, abajo;
    public static HashMap<String, Image> imagenes;
    private final boolean[] teclas = new boolean[KeyCode.values().length];
    private Stage ventana;
    private StackPane root;
    private Scene escena;
    private Canvas canvas;
    private GraphicsContext graficos;
    private AnimationTimer animationTimer;
    private GestorPuntuaciones gestor;
    private Escenario escenarioMenu;
    private Partida partida;
    private String pantalla = "MENU";
    private boolean disparando;
    private double tiempoMenu;
    private long ultimoNano;

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage ventana) {
        this.ventana = ventana;
        inicializarComponentes();
        cargarImagenes();
        gestionarEventos();
        ventana.setTitle("Última Ruta: Escape Zombi");
        ventana.getIcons().add(Recursos.obtener("jugador"));
        ventana.setScene(escena);
        ventana.setResizable(false);
        ventana.focusedProperty().addListener((observable, anterior, actual) -> {
            if (!actual) {
                limpiarTeclas();
                if (pantalla.equals("JUEGO")) { mostrarPausa(); }
            }
        });
        mostrarMenu();
        ventana.show();
        cicloJuego();
    }

    public void inicializarComponentes() {
        canvas = new Canvas(ANCHO, ALTO);
        graficos = canvas.getGraphicsContext2D();
        root = new StackPane(canvas);
        escena = new Scene(root, ANCHO, ALTO);
        escena.getStylesheets().add(getClass().getResource("/com/unah/estilo.css").toExternalForm());
        gestor = new GestorPuntuaciones();
        escenarioMenu = new Escenario();
    }

    public void cargarImagenes() { Recursos.cargar(); imagenes = Recursos.getImagenes(); }

    private Label etiqueta(String texto, String clase) {
        Label label = new Label(texto);
        label.getStyleClass().add(clase);
        label.setWrapText(true);
        label.setMaxWidth(450);
        label.setAlignment(Pos.CENTER);
        return label;
    }

    private Button boton(String texto, boolean principal, EventHandler<ActionEvent> accion) {
        Button button = new Button(texto);
        button.getStyleClass().add(principal ? "principal" : "secundario");
        button.setMinWidth(290);
        button.setOnAction(accion);
        return button;
    }

    private VBox panel() {
        VBox box = new VBox(13);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(28));
        box.setMaxSize(530, VBox.USE_PREF_SIZE);
        box.getStyleClass().add("panel");
        return box;
    }

    private void ponerPanel(Node panel) {
        root.getChildren().setAll(canvas);
        if (panel != null) { root.getChildren().add(panel); }
    }

    private void mostrarMenu() {
        pantalla = "MENU";partida = null;limpiarTeclas();
        VBox marca = new VBox(13);marca.setAlignment(Pos.TOP_LEFT);marca.setPrefWidth(360);
        marca.setMaxWidth(360);
        Label distintivo = etiqueta("UNA CIUDAD. UNA ÚLTIMA OPORTUNIDAD.","distintivo");
        Label primera = etiqueta("ÚLTIMA","tituloPortada");
        Label segunda = etiqueta("RUTA","tituloPortada");
        for (Label linea : new Label[]{primera,segunda}) {
            linea.setMinSize(350,88);linea.setPrefSize(350,88);linea.setMaxSize(350,88);
            linea.setWrapText(false);linea.setAlignment(Pos.CENTER_LEFT);
            linea.setStyle("-fx-text-alignment:left;");
        }
        VBox titulo = new VBox(-8,primera,segunda);
        titulo.setAlignment(Pos.TOP_LEFT);
        Label sub = etiqueta("E S C A P E   Z O M B I","subtituloPortada");
        Label historia = etiqueta("El refugio sigue en pie.\nAtravesá la ciudad y encontrá tu salida.","historia");
        historia.setAlignment(Pos.CENTER_LEFT);historia.setStyle("-fx-text-alignment:left;");
        marca.getChildren().addAll(distintivo,titulo,sub,historia);
        VBox.setMargin(historia,new Insets(12,0,0,0));
        VBox opciones = new VBox(13);opciones.getStyleClass().add("panelMenu");
        opciones.setPadding(new Insets(26));opciones.setAlignment(Pos.CENTER_LEFT);
        opciones.setMaxSize(310,VBox.USE_PREF_SIZE);opciones.setMinWidth(310);
        opciones.getChildren().addAll(etiqueta("TU DESTINO","distintivo"),etiqueta("REFUGIO NORTE","tituloMenu"));
        Label ruta = etiqueta("01  Distrito Sur\n02  Avenida Central\n03  Perímetro Norte","rutaMenu");
        ruta.setStyle("-fx-text-alignment:left;");ruta.setAlignment(Pos.CENTER_LEFT);
        opciones.getChildren().add(ruta);
        Button[] botones = {
            boton("INICIAR ESCAPE  →",true,e -> iniciarPartida()),
            boton("CÓMO JUGAR",false,e -> mostrarAyuda()),
            boton("MEJORES MARCAS",false,e -> mostrarPuntuaciones()),
            boton("SALIR",false,e -> Platform.exit())
        };
        for (Button boton : botones) { boton.setMinWidth(258);boton.setPrefWidth(258);boton.setMaxWidth(258);opciones.getChildren().add(boton); }
        HBox menu = new HBox(65,marca,opciones);menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(40));menu.setMaxSize(ANCHO,ALTO);
        ponerPanel(menu);
    }

    private void iniciarPartida() {
        partida = new Partida();
        pantalla = "JUEGO";
        limpiarTeclas();
        ponerPanel(null);
        canvas.requestFocus();
    }

    private void mostrarPausa() {
        if (!pantalla.equals("JUEGO")) { return; }
        pantalla = "PAUSA";
        limpiarTeclas();
        VBox pausa = panel();
        pausa.getChildren().addAll(etiqueta("RESPIRÁ. SEGUÍ VIVO.", "tituloMedio"),
            etiqueta("La ciudad está en pausa.", "cuerpo"),
            boton("CONTINUAR", true, e -> continuar()),
            boton("VOLVER AL MENÚ", false, e -> mostrarMenu()));
        ponerPanel(pausa);
    }

    private void continuar() {
        pantalla = "JUEGO";
        limpiarTeclas();
        ponerPanel(null);
        canvas.requestFocus();
    }

    private void mostrarAyuda() {
        pantalla = "AYUDA";
        VBox ayuda = panel();
        ayuda.getChildren().addAll(etiqueta("SOBREVIVÍ A LA RUTA", "tituloMedio"),
            etiqueta("Llegá a la entrada del Refugio Norte, al final del mapa.", "cuerpo"));
        ayuda.getChildren().add(filaAyuda("FLECHAS / WASD", "Moverte en ocho direcciones"));
        ayuda.getChildren().add(filaAyuda("ESPACIO", "Disparar hacia arriba"));
        ayuda.getChildren().add(filaAyuda("P / ESC", "Pausar y continuar"));
        ayuda.getChildren().addAll(
            etiqueta("Los vehículos, barricadas y escombros bloquean el paso.\nRodealos para avanzar. Los zombis te quitan vidas.", "cuerpo"),
            etiqueta("Botiquín: +1 vida y 75 puntos.\nSuministros: 150 puntos.\nDisparo doble: 8 segundos y 50 puntos.\nAcercate a un sobreviviente: rescate y 300 puntos.\nLlegar al refugio: 1000 puntos más 200 por vida.", "detalle"),
            boton("VOLVER", true, e -> mostrarMenu()));
        ponerPanel(ayuda);
    }

    private HBox filaAyuda(String tecla, String descripcion) {
        Label key = new Label(tecla);
        key.getStyleClass().add("tecla");
        key.setMinWidth(145);
        Label desc = new Label(descripcion);
        desc.getStyleClass().add("detalle");
        HBox fila = new HBox(12, key, desc);
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }

    private void mostrarPuntuaciones() {
        pantalla = "RECORDS";
        VBox records = panel();
        records.getChildren().addAll(etiqueta("LOS QUE LLEGARON LEJOS", "tituloMedio"),
            etiqueta("Las diez mejores puntuaciones", "cuerpo"));
        GridPane tabla = new GridPane();
        tabla.setHgap(18);
        tabla.setVgap(9);
        tabla.setAlignment(Pos.CENTER);
        ArrayList<Puntuacion> lista = gestor.getPuntuaciones();
        for (int i = 0; i < 10; i++) {
            Label puesto = new Label(String.format("%02d", i + 1));
            puesto.getStyleClass().add(i < 3 ? "puestoDestacado" : "detalle");
            Label nombre = new Label(i < lista.size() ? lista.get(i).getNombre() : "—");
            nombre.getStyleClass().add("detalle");
            nombre.setMinWidth(190);
            Label puntos = new Label(i < lista.size() ? String.valueOf(lista.get(i).getPuntos()) : "—");
            puntos.getStyleClass().add("detalle");
            tabla.add(puesto, 0, i);
            tabla.add(nombre, 1, i);
            tabla.add(puntos, 2, i);
        }
        records.getChildren().add(tabla);
        if (!gestor.getError().isEmpty()) { records.getChildren().add(etiqueta(gestor.getError(), "detalle")); }
        records.getChildren().add(boton("VOLVER", true, e -> mostrarMenu()));
        ponerPanel(records);
    }

    private void mostrarResultado() {
        pantalla = "RESULTADO";
        limpiarTeclas();
        boolean victoria = partida.getEstado() == EstadoPartida.VICTORIA;
        VBox resultado = panel();
        resultado.getChildren().addAll(
            etiqueta(victoria ? "A SALVO" : "LA RUTA TERMINÓ", "insignia"),
            etiqueta(victoria ? "LLEGASTE AL REFUGIO" : "NO LOGRASTE ESCAPAR", "tituloMedio"),
            etiqueta(partida.getMotivo(), "cuerpo"),
            etiqueta(String.valueOf(partida.getPuntuacion()), "puntosFinales"),
            etiqueta("PUNTOS", "subtitulo"),
            etiqueta("Avance: " + partida.getAvance() + "%   Zombis: " + partida.getEliminados()
                + "   Objetos: " + partida.getRecolectados(), "detalle"),
            etiqueta("Sobrevivientes rescatados: " + partida.getRescatados() + "/" + partida.getTotalRescates(), "detalle"),
            boton("VOLVER A INTENTAR", true, e -> iniciarPartida()),
            boton("MENÚ PRINCIPAL", false, e -> mostrarMenu()));
        ponerPanel(resultado);
        if (gestor.califica(partida.getPuntuacion())) { Platform.runLater(() -> solicitarNombre()); }
    }

    private void solicitarNombre() {
        if (!pantalla.equals("RESULTADO")) { return; }
        TextInputDialog dialogo = new TextInputDialog("Jugador");
        dialogo.initOwner(ventana);
        dialogo.setTitle("Nueva puntuación destacada");
        dialogo.setHeaderText("Entraste en las diez mejores puntuaciones");
        dialogo.setContentText("Nombre (máximo 20 caracteres):");
        dialogo.getDialogPane().getStylesheets().add(getClass().getResource("/com/unah/estilo.css").toExternalForm());
        while (true) {
            Optional<String> nombre = dialogo.showAndWait();
            if (!nombre.isPresent()) { break; }
            if (!GestorPuntuaciones.nombreValido(nombre.get())) {
                dialogo.setHeaderText("Usá de 1 a 20 letras, números, espacios, puntos o guiones.");
                continue;
            }
            if (!gestor.agregar(nombre.get(), partida.getPuntuacion())) {
                Alert aviso = new Alert(Alert.AlertType.ERROR, gestor.getError());
                aviso.initOwner(ventana);
                aviso.setHeaderText("No se guardó la puntuación");
                aviso.showAndWait();
            }
            break;
        }
        limpiarTeclas();
    }

    public void gestionarEventos() {
        escena.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent evento) {
                KeyCode tecla = evento.getCode();
                boolean nueva = !teclas[tecla.ordinal()];
                teclas[tecla.ordinal()] = true;
                if (nueva && (tecla == KeyCode.P || tecla == KeyCode.ESCAPE)) {
                    if (pantalla.equals("JUEGO")) { mostrarPausa(); }
                    else if (pantalla.equals("PAUSA")) { continuar(); }
                    else if (tecla == KeyCode.ESCAPE && !pantalla.equals("RESULTADO")) { mostrarMenu(); }
                } else if (nueva && tecla == KeyCode.ENTER) {
                    if (pantalla.equals("MENU") || pantalla.equals("RESULTADO")) { iniciarPartida(); }
                    else if (pantalla.equals("PAUSA")) { continuar(); }
                }
                if (pantalla.equals("JUEGO") || tecla == KeyCode.ENTER) { evento.consume(); }
            }
        });
        escena.setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent evento) { teclas[evento.getCode().ordinal()] = false; }
        });
    }

    private void limpiarTeclas() {
        for (int i = 0; i < teclas.length; i++) {
            if (i != KeyCode.P.ordinal() && i != KeyCode.ESCAPE.ordinal()
                    && i != KeyCode.ENTER.ordinal()) { teclas[i] = false; }
        }
        arriba = abajo = izquierda = derecha = disparando = false;
    }

    public void cicloJuego() {
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long ahora) {
                if (ultimoNano == 0) { ultimoNano = ahora; return; }
                double dt = Math.min((ahora - ultimoNano) / 1000000000.0, 0.033);
                ultimoNano = ahora;
                tiempoMenu += dt;
                actualizar(dt);
                pintar();
            }
        };
        animationTimer.start();
    }

    public void actualizar(double dt) {
        if (!pantalla.equals("JUEGO")) { return; }
        arriba = teclas[KeyCode.UP.ordinal()] || teclas[KeyCode.W.ordinal()];
        abajo = teclas[KeyCode.DOWN.ordinal()] || teclas[KeyCode.S.ordinal()];
        izquierda = teclas[KeyCode.LEFT.ordinal()] || teclas[KeyCode.A.ordinal()];
        derecha = teclas[KeyCode.RIGHT.ordinal()] || teclas[KeyCode.D.ordinal()];
        disparando = teclas[KeyCode.SPACE.ordinal()];
        partida.actualizar(dt, arriba, abajo, izquierda, derecha, disparando);
        if (partida.getEstado() != EstadoPartida.EN_CURSO) { mostrarResultado(); }
    }

    public void pintar() {
        graficos.setFill(Color.web("#10222b"));graficos.fillRect(0,0,ANCHO,ALTO);
        graficos.setTextAlign(TextAlignment.LEFT);
        if (partida == null) { pintarFondoMenu(); }
        else {
            graficos.save();graficos.beginPath();
            graficos.rect(0,Escenario.HUD,ANCHO,Escenario.VISTA);graficos.clip();
            pintarPartida();graficos.restore();pintarIndicadores();
        }
        if (!pantalla.equals("JUEGO") && !pantalla.equals("MENU")) {
            graficos.setFill(Color.color(.015,.04,.065,.65));graficos.fillRect(0,0,ANCHO,ALTO);
        }
    }

    private void pintarFondoMenu() {
        Image portada = Recursos.obtener("portada");
        double escala = Math.max(ANCHO/portada.getWidth(),ALTO/portada.getHeight());
        graficos.drawImage(portada,0,0,portada.getWidth()*escala,portada.getHeight()*escala);
        graficos.setFill(new LinearGradient(0,0,1,0,true,CycleMethod.NO_CYCLE,
            new Stop(0,Color.color(.02,.06,.09,.35)),new Stop(.5,Color.color(.02,.06,.09,.1)),
            new Stop(1,Color.color(.02,.06,.09,.65))));
        graficos.fillRect(0,0,ANCHO,ALTO);
        graficos.setFill(Color.color(1,.8,.52,.25));
        for (int i=0;i<22;i++) {
            double x=(i*139+tiempoMenu*6)%ANCHO;
            double y=(i*79+Math.sin(tiempoMenu*.4+i)*10)%ALTO;
            graficos.fillOval(x,y,2,2);
        }
    }

    private void pintarPartida() {
        double camara=partida.getCamara(),tiempo=partida.getTiempo();
        partida.getEscenario().pintar(graficos,camara,tiempo);
        for (Item item:partida.getItems()) { item.pintar(graficos,camara,tiempo); }
        for (Sobreviviente sobreviviente:partida.getSobrevivientes()) { sobreviviente.pintar(graficos,camara,tiempo); }
        for (Obstaculo obstaculo:partida.getObstaculos()) { obstaculo.pintar(graficos,camara,tiempo); }
        for (Zombi zombi:partida.getZombis()) { zombi.pintar(graficos,camara,tiempo); }
        for (Disparo disparo:partida.getDisparos()) { disparo.pintar(graficos,camara,tiempo); }
        boolean parpadea=partida.getProteccion()>0 && ((int)(tiempo*12))%2==0;
        graficos.setGlobalAlpha(parpadea?.4:1);
        partida.getJugador().pintar(graficos,camara,tiempo);graficos.setGlobalAlpha(1);
        if (partida.getFogonazo()>0) {
            double x=partida.getJugador().getX()+Jugador.ANCHO/2;
            double y=partida.getJugador().getY()-camara+Escenario.HUD;
            graficos.setFill(Color.web("#ffe6b0"));
            int cantidad = partida.getTiempoDisparoDoble()>0 ? 2 : 1;
            for (int i=0;i<cantidad;i++) {
                double origen = x+(cantidad==2 ? (i==0 ? -10 : 10) : 0);
                graficos.fillPolygon(new double[]{origen-7,origen-3,origen,origen+4,origen+7,origen},
                    new double[]{y-3,y-9,y-20,y-10,y-3,y-5},6);
            }
        }
        for (Efecto efecto:partida.getEfectos()) { efecto.pintar(graficos,camara); }
        for (TextoFlotante texto:partida.getTextos()) { texto.pintar(graficos,camara); }
        graficos.setFill(new LinearGradient(0,0,1,0,true,CycleMethod.NO_CYCLE,
            new Stop(0,Color.color(.01,.04,.06,.27)),new Stop(.25,Color.TRANSPARENT),
            new Stop(.75,Color.TRANSPARENT),new Stop(1,Color.color(.01,.04,.06,.27))));
        graficos.fillRect(0,Escenario.HUD,ANCHO,Escenario.VISTA);
        if (partida.getProteccion()>1.03) {
            graficos.setStroke(Color.color(1,.34,.25,.6));graficos.setLineWidth(5);
            graficos.strokeRect(2,Escenario.HUD+2,ANCHO-4,Escenario.VISTA-4);
        }
        if (partida.getAvisoZona()>0) {
            double alfa=Math.min(1,partida.getAvisoZona());graficos.save();graficos.setGlobalAlpha(alfa);
            graficos.setFill(Color.color(.03,.10,.14,.9));graficos.fillRoundRect(230,Escenario.HUD+17,404,43,8,8);
            graficos.setFill(Color.web("#8fe6d7"));graficos.setFont(Font.font("SansSerif",FontWeight.BOLD,14));
            graficos.setTextAlign(TextAlignment.CENTER);
            graficos.fillText("SECTOR 0"+(partida.getZona()+1)+"  /  "+partida.getNombreZona(),ANCHO/2,Escenario.HUD+44);
            graficos.restore();
        }
        pintarBonoActivo();
        if (partida.getTiempoBloqueo()>.18) {
            double y=partida.getJugador().getY()-camara+Escenario.HUD-20;
            graficos.setFill(Color.web("#ffd18a"));graficos.setFont(Font.font("SansSerif",FontWeight.BOLD,11));
            graficos.setTextAlign(TextAlignment.CENTER);
            graficos.fillText("BUSCÁ UN PASO LIBRE",partida.getJugador().getX()+Jugador.ANCHO/2,y);
        }
        graficos.setFill(Color.color(.03,.09,.12,.9));graficos.fillRect(0,ALTO-29,ANCHO,29);
        graficos.setFont(Font.font("SansSerif",10));graficos.setFill(Color.web("#afc8c9"));
        graficos.setTextAlign(TextAlignment.LEFT);
        graficos.fillText("WASD / FLECHAS   MOVER",20,ALTO-11);
        graficos.fillText("ESPACIO   DISPARAR",320,ALTO-11);
        graficos.setTextAlign(TextAlignment.RIGHT);graficos.fillText("P / ESC   PAUSA",ANCHO-20,ALTO-11);
        graficos.setTextAlign(TextAlignment.LEFT);
    }

    private void pintarBonoActivo() {
        if (partida.getTiempoDisparoDoble()<=0) { return; }
        double x=ANCHO-218,y=Escenario.HUD+16;
        graficos.save();
        graficos.setFill(Color.color(.04,.17,.24,.94));
        graficos.fillRoundRect(x,y,202,50,8,8);
        graficos.setStroke(Color.web("#5ad3ef"));
        graficos.setLineWidth(1);
        graficos.strokeRoundRect(x,y,202,50,8,8);
        graficos.drawImage(Recursos.obtener("disparo_doble"),x+8,y+8,26,31);
        graficos.setFill(Color.web("#b4f1ff"));
        graficos.setFont(Font.font("SansSerif",FontWeight.BOLD,10));
        graficos.setTextAlign(TextAlignment.LEFT);
        graficos.fillText("DISPARO DOBLE",x+42,y+21);
        graficos.setTextAlign(TextAlignment.RIGHT);
        graficos.setFont(Font.font("SansSerif",FontWeight.BOLD,14));
        graficos.fillText((int)Math.ceil(partida.getTiempoDisparoDoble())+"s",x+187,y+23);
        graficos.setFill(Color.web("#305563"));
        graficos.fillRoundRect(x+42,y+33,145,5,3,3);
        graficos.setFill(Color.web("#66e4ff"));
        graficos.fillRoundRect(x+42,y+33,145*partida.getTiempoDisparoDoble()/Partida.DURACION_DISPARO_DOBLE,5,3,3);
        graficos.restore();
    }

    private void pintarIndicadores() {
        graficos.setFill(Color.web("#0e202a"));graficos.fillRect(0,0,ANCHO,Escenario.HUD);
        graficos.setStroke(Color.web("#32535a"));graficos.setLineWidth(1);
        graficos.strokeLine(0,Escenario.HUD-.5,ANCHO,Escenario.HUD-.5);
        graficos.setFill(Color.web("#8ba8ad"));graficos.setFont(Font.font("SansSerif",FontWeight.BOLD,9));
        graficos.fillText("PUNTUACIÓN",22,19);graficos.fillText("VIDAS",225,19);
        graficos.fillText("ELIMINADOS",365,19);graficos.fillText("RESCATADOS",470,19);
        graficos.fillText("0"+(partida.getZona()+1)+" / "+partida.getNombreZona(),600,19);
        graficos.setFill(Color.web("#f6eddb"));graficos.setFont(Font.font("SansSerif",FontWeight.BOLD,27));
        graficos.fillText(String.format("%05d",partida.getPuntuacion()),22,51);
        graficos.setFont(Font.font("SansSerif",FontWeight.BOLD,23));
        graficos.fillText(String.format("%02d",partida.getEliminados()),365,50);
        graficos.fillText(partida.getRescatados()+"/"+partida.getTotalRescates(),470,50);
        for (int i=0;i<3;i++) {
            double x=225+i*28,y=32;
            graficos.setFill(Color.web(i<partida.getJugador().getVida()?"#f19d87":"#344b53"));
            graficos.fillOval(x,y,12,12);graficos.fillOval(x+8,y,12,12);
            graficos.fillPolygon(new double[]{x,x+20,x+10},new double[]{y+8,y+8,y+23},3);
        }
        graficos.setFill(Color.web("#29424b"));graficos.fillRoundRect(600,36,200,9,5,5);
        graficos.setFill(Color.web("#70ddcc"));graficos.fillRoundRect(600,36,200*partida.getAvance()/100.0,9,5,5);
        graficos.setFill(Color.web("#d7efe9"));graficos.setFont(Font.font("SansSerif",FontWeight.BOLD,14));
        graficos.fillText(partida.getAvance()+"%",812,47);
    }

    @Override
    public void stop() { if (animationTimer != null) { animationTimer.stop(); } }
}
