package com.unah;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import com.unah.clases.Enemigo;
import com.unah.clases.Item;
import com.unah.clases.JefeFinal;
import com.unah.clases.JugadorAnimado;
import com.unah.clases.Proyectil;
import com.unah.clases.RegistroPuntuaciones;
import com.unah.clases.Tile;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

public class App extends Application{
	private Scene escena;
	private Group root;
	private Canvas canvas;
	private GraphicsContext graficos;
	private JugadorAnimado jugadorAnimado;
	public static boolean derecha=false;
	public static boolean izquierda=false;
	public static boolean arriba=false;
	public static boolean abajo=false;
	public static HashMap<String, Image> imagenes; 
	private Item item;
	private Item item2;
	private Item itemFalso;
	private Item item3;


	//constantes a usar frecuentemente en el proyecto, especialmente porque se debe implementar el scroll vertical
	public static final int ANCHO_VENTANA = 580;
	public static final int ALTO_VENTANA = 480;
	public static final int TAMANIO_TILE = 48;
	public static final int FILAS_MAPA = 100;
	public static final int COLUMNAS_MAPA = 12;
	public static final int ALTO_MAPA = FILAS_MAPA * TAMANIO_TILE;
	public static final int ANCHO_MAPA = COLUMNAS_MAPA * TAMANIO_TILE;

	private double camaraY = 0;
	private static final double LIMITE_SCROLL = 240;
	
	private ArrayList<Tile> tiles;
	private ArrayList<Proyectil> proyectiles;
	
	private int[][] mapa = new int[FILAS_MAPA][COLUMNAS_MAPA];

	//atributos para manejar los enemigos
	private ArrayList<Enemigo> enemigos;
	private boolean enemigoUnoActivado = false;
	private boolean enemigoDosActivado = false;
	private boolean jefeActivado = false;
	private boolean juegoTerminado = false;
	private boolean victoria = false;

	private String nombreJugador = "";
	private Scene escenaInicio;
	private Scene escenaFinal;

	private RegistroPuntuaciones registroPuntuaciones = new RegistroPuntuaciones();
	
	public static void main(String[] args) {
		launch(args);
	}

	@Override
	public void start(Stage ventana) throws Exception {
		inicializarComponentes();
		graficos = canvas.getGraphicsContext2D();
		root.getChildren().add(canvas);
		ventana.setScene(escena);
		ventana.setTitle("Epic Soldier Quest");
		gestionarEventos();
		mostrarPantallaInicio(ventana);
		ventana.show();	
	}
	
	public void inicializarComponentes() {
		jugadorAnimado = new JugadorAnimado(250,ALTO_MAPA - 80,"soldier",3,"descanso");

		root = new Group();
		escena = new Scene(root, ANCHO_VENTANA, ALTO_VENTANA);
		canvas = new Canvas(ANCHO_VENTANA, ALTO_VENTANA);
		imagenes = new HashMap<String, Image>();
		camaraY = ALTO_MAPA - ALTO_VENTANA; //establece la posicion de la camara cuando empieza el juego
		item = new Item(300, 4500, "item");
		item2 = new Item(200, 2700, "item");
		itemFalso = new Item(130, 1200, "itemTrampa");
		item3 = new Item(285, 400, "item");

		cargarImagenes();
		generarMapa();
		cargarTiles();
		proyectiles = new ArrayList<>();
		enemigos = new ArrayList<>();
	}

	
	public void cargarImagenes() {
		imagenes.put("tilemap", new Image(getClass().getResource("/tilemap.png").toExternalForm()));
		imagenes.put("soldier", new Image(getClass().getResource("/soldier.png").toExternalForm()));
		imagenes.put("item", new Image(getClass().getResource("/item.png").toExternalForm()));
		imagenes.put("itemTrampa", new Image(getClass().getResource("/itemTrampa.png").toExternalForm()));
		imagenes.put("proyectil", new Image(getClass().getResource("/proyectil.png").toExternalForm()));
		imagenes.put("background", new Image(getClass().getResource("/background.png").toExternalForm()));
		imagenes.put("enemigoUno", new Image(getClass().getResource("/enemigoUno.png").toExternalForm()));
		imagenes.put("enemigoDos", new Image(getClass().getResource("/enemigoDos.png").toExternalForm()));
		imagenes.put("finalBoss", new Image(getClass().getResource("/finalBoss.png").toExternalForm()));
	}
	

	public void pintar() {
		graficos.clearRect(0,0,ANCHO_VENTANA,ALTO_VENTANA);

		Image fondo = imagenes.get("background");
		double desplazamientoFondo = camaraY % ALTO_VENTANA;

		graficos.drawImage(fondo,0,-desplazamientoFondo,ANCHO_VENTANA,ALTO_VENTANA);
		graficos.drawImage(fondo,0,ALTO_VENTANA - desplazamientoFondo,ANCHO_VENTANA,ALTO_VENTANA);
		graficos.save();
		graficos.translate(0, -camaraY);


		for (Tile tile : tiles) {
			if (tileVisible(tile.getY(), TAMANIO_TILE)) {
				tile.pintar(graficos);
			}
		}

		item.pintar(graficos);
		item2.pintar(graficos);
		itemFalso.pintar(graficos);
		item3.pintar(graficos);
		for (Proyectil p : proyectiles) {p.pintar(graficos);}
		jugadorAnimado.pintar(graficos);

		for (Enemigo enemigo : enemigos) {
			enemigo.pintar(graficos);
		}

		graficos.restore();

		jugadorAnimado.datosJugador(graficos);
		mostrarCoordenadas();
	}
	
	public void cargarTiles() {
		tiles = new ArrayList<Tile>();

		for (int i = 0; i < mapa.length; i++) {
			for (int j = 0; j < mapa[i].length; j++) {
				if (mapa[i][j] != 0) {
					tiles.add(new Tile(
						mapa[i][j],
						j * TAMANIO_TILE,
						i * TAMANIO_TILE,
						"tilemap"
					));
				}
			}
		}
	}
	
	public void insertarZona(int[][] zona, int filaInicial) { //para agregar las zonas del mapa a un mapa general
		for (int i = 0; i < zona.length; i++) {
			for (int j = 0; j < zona[i].length; j++) {
				mapa[filaInicial + i][j] = zona[i][j];
			}
		}
	}

	private int[][] zonaInicial = {
		{0,0,6,5,5,5,5,4,0,0,0,0},
		{0,0,1,2,5,5,5,7,0,0,0,4},
		{0,0,1,8,6,5,5,5,4,0,0,0},
		{0,0,4,0,8,6,5,5,2,1,0,4},
		{0,4,0,0,4,5,5,7,8,2,0,0},
		{0,0,0,3,3,5,5,7,8,0,0,1},
		{0,4,0,0,3,5,5,4,0,0,1,0},
		{2,0,4,0,0,6,5,5,7,0,0,0},
		{8,1,0,1,6,5,5,5,7,4,0,0},
		{8,0,2,6,5,5,5,7,4,4,0,0}
	};

	private int[][] zonaBosque = {
		{1,0,8,6,5,5,5,7,0,0,0,0},
		{0,0,1,2,6,5,5,7,1,0,1,0},
		{0,0,0,1,0,0,0,4,2,1,0,1},
		{3,0,0,0,0,0,0,0,0,0,0,0},
		{2,4,0,4,5,0,0,0,0,0,4,2},
		{1,4,2,6,5,5,7,0,0,0,0,1},
		{0,0,2,3,0,0,0,0,1,2,0,1},
		{2,0,1,0,0,4,6,5,7,1,0,0},
		{1,0,0,0,0,6,5,5,7,0,4,3},
		{3,1,1,0,6,5,5,5,7,0,0,1}
	};
	
	private int[][] zonaIntermedia = {
		{1,0,0,0,6,5,5,7,0,0,0,2},
		{2,1,2,1,0,6,5,5,7,0,0,1},
		{1,6,5,2,1,0,0,0,4,0,0,2},
		{2,6,5,7,2,6,5,7,0,0,0,1},
		{1,0,0,0,0,0,0,0,0,6,5,2},
		{2,1,0,0,0,0,0,3,3,3,5,1},
		{1,4,3,0,4,5,7,0,0,3,0,2},
		{2,4,1,3,0,6,5,2,0,0,0,1},
		{1,5,2,1,0,0,0,2,3,6,5,2},
		{2,0,5,7,0,0,0,0,0,1,0,1}
	};

	private int[][] zonaFinal = {
		{1,2,1,2,1,2,1,2,1,2,1,2},
		{1,1,0,0,0,0,0,0,0,3,2,2},
		{2,0,0,0,6,5,4,0,0,0,3,1},
		{1,0,0,6,5,4,0,0,0,0,0,2},
		{2,0,0,4,0,0,0,0,0,0,0,1},
		{1,0,4,0,4,0,0,0,6,5,5,2},
		{2,0,6,5,5,7,0,0,4,0,0,1},
		{1,0,2,0,0,0,0,0,0,1,0,2},
		{0,0,4,3,6,5,5,7,0,0,0,3},
		{3,3,0,4,0,6,5,5,7,3,4,0}
	};

	public void generarMapa() {
		mapa = new int[FILAS_MAPA][COLUMNAS_MAPA];
		insertarZona(zonaInicial, 90);
		insertarZona(zonaBosque, 80);
		insertarZona(zonaIntermedia, 70);
		insertarZona(zonaBosque, 60);
		insertarZona(zonaIntermedia, 50);
		insertarZona(zonaBosque, 40);
		insertarZona(zonaIntermedia, 30);
		insertarZona(zonaBosque, 20);
		insertarZona(zonaIntermedia, 10);
		insertarZona(zonaFinal, 0);
	}

	public void actualizarCamara() {
		double nuevaCamaraY =
			jugadorAnimado.getY() - LIMITE_SCROLL;
			camaraY = Math.max(0,Math.min(nuevaCamaraY, ALTO_MAPA - ALTO_VENTANA));
	}

	public boolean tileVisible(double y, double alto) {
		return y + alto >= camaraY && y <= camaraY + ALTO_VENTANA;
	}

	public void gestionarEventos() {
		//Evento cuando se presiona una tecla
		escena.setOnKeyPressed(new EventHandler<KeyEvent>() {
			@Override
			public void handle(KeyEvent evento) {
					//Aqui tengo que poner el codigo para identificar cuando se presiono una tecla
					switch (evento.getCode().toString()) {
						case "RIGHT":
						case "D":
							derecha=true;
							jugadorAnimado.setDireccion(1);
							jugadorAnimado.setAnimacionActual("correr");
							break;
						case "LEFT":
						case "A":
							izquierda=true;
							jugadorAnimado.setAnimacionActual("correr");
							jugadorAnimado.setDireccion(-1);
						break;
						case "UP":
						case "W":
							arriba=true;
							jugadorAnimado.setAnimacionActual("correr");
							break;
						case "DOWN":
						case "S":
							abajo=true;
							jugadorAnimado.setAnimacionActual("correr");
							break;
						case "SPACE":
							jugadorAnimado.saltar();
							break;
						case "SHIFT":
							jugadorAnimado.setVelocidad(7);
							break;
						case "X":
							Proyectil nuevo = jugadorAnimado.disparar();
							if (nuevo != null) {
								proyectiles.add(nuevo);
								//System.out.println("Proyectiles en pantalla: " + proyectiles.size());
							}
							break;
					}
			}			
		});
		
		escena.setOnKeyReleased(new EventHandler<KeyEvent>() {

			@Override
			public void handle(KeyEvent evento) {
				//Aqui tengo que poner el codigo para identificar cuando se soltó una tecla
				switch (evento.getCode().toString()) {
				case "RIGHT":
				case "D":
					derecha=false;
					jugadorAnimado.setAnimacionActual("descanso");
					break;
				case "LEFT":
				case "A":
					izquierda=false;
					jugadorAnimado.setAnimacionActual("descanso");
				break;
				case "UP":
				case "W":
					arriba=false;
					jugadorAnimado.setAnimacionActual("descanso");
					break;
				case "DOWN":
				case "S":
					abajo=false;
					jugadorAnimado.setAnimacionActual("descanso");
					break;
				case "SPACE":
					break;
				case "SHIFT":
					jugadorAnimado.setVelocidad(3);
					break;
				case "X":
					break;
			}
				
		}
			
	});
		
}

	public void cicloJuego(Stage primaryStage) {
		AnimationTimer animationTimer = new AnimationTimer() {
			private long tiempoInicial = -1;
			private long tiempoAnterior = -1;

			//Esta rutina simula un ciclo de 60FPS
			@Override
			public void handle(long tiempoActual) {
				if (tiempoInicial == -1) {
					tiempoInicial = tiempoActual;
					tiempoAnterior = tiempoActual;
				}

				double t = (tiempoActual - tiempoInicial) / 1000000000.0;

				double deltaTime = (tiempoActual - tiempoAnterior) / 1000000000.0;
				tiempoAnterior = tiempoActual;
				deltaTime = Math.min(deltaTime, 0.05);
		
				pintar();
				actualizar(t, deltaTime);

				if (juegoTerminado) {
					this.stop();
					pantallaFinal(primaryStage);
				}
			}
		};
		animationTimer.start(); //Inicia el ciclo
	}
	
	public void actualizar(double t, double deltaTime) {
		if (juegoTerminado) {
			return;
		}

		jugadorAnimado.actualizarAnimacion(t);
		jugadorAnimado.mover(tiles);
		jugadorAnimado.verificarSalto();
		jugadorAnimado.actualizarDisparo(deltaTime);

		jugadorAnimado.verificarColisionesItem(item);
		jugadorAnimado.verificarColisionesItem(item2);
		jugadorAnimado.verificarColisionesItem(item3);
		jugadorAnimado.verificarColisionesItem(itemFalso);


		actualizarCamara();
		actualizarEnemigos(deltaTime);

		if (jugadorAnimado.derrotado()) {
			juegoTerminado = true;
			victoria = false;
			return;
		}

		for (Proyectil p : proyectiles) {
			p.actualizar(deltaTime);
		}

		verificarImpactosProyectiles();
		proyectiles.removeIf(p -> p.salio(camaraY));

		eliminarEnemigosDerrotados();
	}

	public void mostrarCoordenadas(){
		graficos.setFill(Color.DARKGRAY);
		graficos.fillText("X: " + (int) jugadorAnimado.getX(),20, 80);
		graficos.fillText("Y: " + (int) jugadorAnimado.getY(),20, 100);
	}

	public void generarEnemigos() {

		if (jugadorAnimado.getY() <= 3900 && !enemigoUnoActivado) {
			Enemigo enemigoUno =  new Enemigo(
					205,
					3600,
					"enemigoUno",
					2,
					4,
					1,
					2
			);
			enemigoUno.setPuntuacion(100);
			enemigos.add(enemigoUno);
			enemigoUnoActivado = true;
		}

		if (jugadorAnimado.getY() <= 2600 && !enemigoDosActivado) {
			Enemigo enemigoDos = new Enemigo(
				170, 
				2350, 
				"enemigoDos", 
				1, 
				8, 
				1, 
				2
			);
			enemigoDos.setPuntuacion(200);
			enemigos.add(enemigoDos);
		    enemigoDosActivado = true;
		}

		if (jugadorAnimado.getY() <= 700 && !jefeActivado) {
			Enemigo jefeFinal = 
				new JefeFinal(
				275, 
				240, 
				"finalBoss", 
				2, 
				"descanso"
			);
			jefeFinal.setPuntuacion(500);
			enemigos.add(jefeFinal);
			jefeActivado = true;
		}
	}

public void actualizarEnemigos(double deltaTime) {
    generarEnemigos();

    for (Enemigo enemigo : enemigos) {
        enemigo.actualizar(jugadorAnimado,tiles,deltaTime);
    }
}

public void verificarImpactosProyectiles() {
    Iterator<Proyectil> iterador = proyectiles.iterator();

    while (iterador.hasNext()) {
        Proyectil p = iterador.next();
        Rectangle hitboxProyectil = p.obtenerRectangulo();

        for (Enemigo enemigo : enemigos) {
            if (enemigo.derrotado()) {
                continue;
            }

            if (hitboxProyectil.intersects(enemigo.getHitbox().getBoundsInLocal())) {
                enemigo.recibirDanio(p.getDamage());
                iterador.remove();
                break;
            }
        }
    }
}

public void eliminarEnemigosDerrotados() {

    Iterator<Enemigo> iterador = enemigos.iterator();
    while (iterador.hasNext()) {
        Enemigo enemigo = iterador.next();
        if (enemigo.derrotado()) {
            jugadorAnimado.aumentarPuntuacion(enemigo.getPuntuacion());
            iterador.remove();
        }
    }

    if (enemigoUnoActivado && enemigoDosActivado && jefeActivado && enemigos.isEmpty() 
		&& !jugadorAnimado.derrotado()) {
        victoria = true;
        juegoTerminado = true;
    }
}


public void pantallaFinal(Stage primaryStage) {
    Label titulo = new Label();
    titulo.setFont(Font.font("Skia", FontWeight.BOLD, 45));

    if (victoria) {
        titulo.setText("VICTORIA");
        titulo.setTextFill(Color.GREEN);
    } else {
        titulo.setText("GAME OVER");
        titulo.setTextFill(Color.RED);
    }

    Label jugador = new Label("Jugador: " + nombreJugador);
    jugador.setFont(Font.font("Skia", 20));
    jugador.setTextFill(Color.WHITE);

    Label vidasRestantes = new Label(
        "Vidas restantes: " + jugadorAnimado.getVidas()
    );

    vidasRestantes.setTextFill(Color.WHITE);
    Button botonReiniciar = new Button("VOLVER A JUGAR");
    botonReiniciar.setPrefWidth(250);
    Button botonMenu = new Button("MENU PRINCIPAL");
    botonMenu.setPrefWidth(250);

    botonReiniciar.setOnAction(evento -> {
        iniciarJuego(primaryStage);
    });

    botonMenu.setOnAction(evento -> {
        mostrarPantallaInicio(primaryStage);
    });

    VBox contenedor = new VBox(20);
    contenedor.setAlignment(Pos.CENTER);
    contenedor.setStyle("-fx-background-color: #18241e;");

    contenedor.getChildren().addAll(
        titulo,
        jugador,
        vidasRestantes,
        botonReiniciar,
        botonMenu
    );

    escenaFinal = new Scene(
        contenedor, ANCHO_VENTANA, ALTO_VENTANA
    );

    primaryStage.setScene(escenaFinal);

	registroPuntuaciones.registrarPuntuacion(jugadorAnimado.getPuntuacion(),jugadorAnimado.getNombre());
}

public void iniciarJuego(Stage primaryStage) {
    juegoTerminado = false;
    victoria = false;
    enemigoUnoActivado = false;
    enemigoDosActivado = false;
    jefeActivado = false;
    arriba = false;
    abajo = false;
    izquierda = false;
    derecha = false;

    inicializarComponentes();
    graficos = canvas.getGraphicsContext2D();
    root.getChildren().add(canvas);
    jugadorAnimado.setNombre(nombreJugador);

    primaryStage.setScene(escena);
    gestionarEventos();
    canvas.requestFocus();
    cicloJuego(primaryStage);
}

public void mostrarPantallaInicio(Stage primaryStage) {
    Label titulo = new Label("Epic Soldier Quest");
    titulo.setFont(Font.font("Skia", FontWeight.BOLD, 40));
    titulo.setTextFill(Color.WHITE);

    Label mensaje = new Label("Ingrese su nombre");
    mensaje.setTextFill(Color.WHITE);
    mensaje.setFont(Font.font("Skia", 18));

    TextField campoNombre = new TextField();
    campoNombre.setPromptText("Ingrese su nombre:");
    campoNombre.setMaxWidth(250);
    campoNombre.setText(nombreJugador);

    Button botonIniciar = new Button("INICIAR JUEGO");
    botonIniciar.setFont(Font.font("Skia", FontWeight.BOLD, 18));

    Label mensajeError = new Label();
    mensajeError.setTextFill(Color.SALMON);

	Label instrucciones = new Label(
		"CONTROLES:\n\n"
		+ "Muevase con WASD o usando las FLECHAS del teclado\n"
		+ "Dispare con X\n"
		+ "Salte con ESPACIO\n"
		+ "Corra con SHIFT"
	);

	instrucciones.setFont(Font.font("Menlo", 14));
	instrucciones.setTextFill(Color.LIGHTGRAY);
	instrucciones.setAlignment(Pos.CENTER);
	instrucciones.setTextAlignment(TextAlignment.CENTER);

    botonIniciar.setOnAction(evento -> {
        if (campoNombre.getText().trim().isEmpty()) {
            mensajeError.setText("Debe ingresar su nombre");
        } else {
            nombreJugador = campoNombre.getText().trim();
            iniciarJuego(primaryStage);
        }
    });


    VBox contenedor = new VBox(15);
    contenedor.setAlignment(Pos.CENTER);
    contenedor.setStyle("-fx-background-color: #18241e;");

    contenedor.getChildren().addAll(
        titulo,
        mensaje,
        campoNombre,
        botonIniciar,
        mensajeError,
		instrucciones
    );

    escenaInicio = new Scene(contenedor, ANCHO_VENTANA, ALTO_VENTANA);
    primaryStage.setScene(escenaInicio);
}

}
