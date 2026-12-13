package com.unah.clases;

import java.util.ArrayList;
import java.util.HashMap;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class JugadorAnimado extends Personaje{
	private String nombre;

	//elementos relacionados al eje Y para coordinar saltos
	private double velocidadY = 0;
	private double gravedad = 0.5;
	private double fuerzaSalto = -7;
	private boolean saltando = false;
	private double posicionInicialY;
	private double alturaSalto = 0;

	private HashMap<String, Animacion> animaciones;
	private String animacionActual;
	private int vidas = 3;
	private int puntuacion = 0;

	//atributos para ataques por disparos
	private double tiempoDisparo = 0;
	private double intervaloDisparo = 0.7;
	private String imagenProyectil;
	
	public JugadorAnimado(double x, double y, String indiceImagen, int velocidad,
			String animacionActual) {
		super(x, y, indiceImagen, velocidad);
		this.animacionActual = animacionActual;
		this.imagenProyectil = "proyectil";
		inicializarAnimaciones();
	}

	public double getVelocidadY() {
		return velocidadY;
	}

	public void setVelocidadY(double velocidadY) {
		this.velocidadY = velocidadY;
	}

	public double getGravedad() {
		return gravedad;
	}

	public void setGravedad(double gravedad) {
		this.gravedad = gravedad;
	}

	public double getFuerzaSalto() {
		return fuerzaSalto;
	}

	public void setFuerzaSalto(double fuerzaSalto) {
		this.fuerzaSalto = fuerzaSalto;
	}

	public boolean isSaltando() {
		return saltando;
	}

	public void setSaltando(boolean saltando) {
		this.saltando = saltando;
	}

	public double getPosicionInicialY() {
		return posicionInicialY;
	}

	public void setPosicionInicialY(double posicionInicialY) {
		this.posicionInicialY = posicionInicialY;
	}

	public HashMap<String, Animacion> getAnimaciones() {
		return animaciones;
	}

	public void setAnimaciones(HashMap<String, Animacion> animaciones) {
		this.animaciones = animaciones;
	}

	public String getAnimacionActual() {
		return animacionActual;
	}

	public void setAnimacionActual(String animacionActual) {
		this.animacionActual = animacionActual;
	}

	public int getVidas() {
		return vidas;
	}

	public void setVidas(int vidas) {
		this.vidas = vidas;
	}


	public String getNombre() {
		return nombre;
	}


	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public int getPuntuacion() {
		return puntuacion;
	}

	public void setPuntuacion(int puntuacion) {
		this.puntuacion = puntuacion;
	}


	//Obtener las coordenas del fragmento de la imagen a pintar
	public void actualizarAnimacion(double t) {
		Rectangle coordenadasActuales = this.animaciones.get(animacionActual).calcularFrame(t);
		this.xImagen = (int)coordenadasActuales.getX();
		this.yImagen = (int)coordenadasActuales.getY();
		this.anchoImagen = (int)coordenadasActuales.getWidth();
		this.altoImagen = (int)coordenadasActuales.getHeight();
	}
	
	public void mover(ArrayList<Tile> tiles) {
		double movimientoX = 0;
		double movimientoY = 0;

		if (App.derecha)
			movimientoX += velocidad;
		if (App.izquierda)
			movimientoX -= velocidad;
		if (App.arriba)
			movimientoY -= velocidad;
		if (App.abajo)
			movimientoY += velocidad;

		evitarColisiones(movimientoX, movimientoY, tiles);
	}

	
	public void saltar() {
		if (!saltando) {
			alturaSalto = 0;
			velocidadY = fuerzaSalto;
			saltando = true;
		}
	}

	public void verificarSalto() {
		if (saltando) {
			alturaSalto -= velocidadY;
			velocidadY += gravedad;

			if (alturaSalto <= 0) {
				alturaSalto = 0;
				velocidadY = 0;
				saltando = false;
			}
		}
	}

	public void pintar(GraphicsContext graficos) {

		double anchoJugador = anchoImagen * 2;
		double altoJugador = altoImagen * 2;

		graficos.save();
		graficos.translate(x,y - alturaSalto);

		if (direccion == -1) {
			graficos.translate(anchoJugador, 0);
			graficos.scale(-1, 1);
		}

		graficos.drawImage(App.imagenes.get(this.indiceImagen),this.xImagen,this.yImagen,
		this.anchoImagen,this.altoImagen,0,0,anchoJugador,altoJugador);

		graficos.restore();

		//mostrarHitbox(graficos);
	}
	
	
	public void inicializarAnimaciones() {
			animaciones = new HashMap<String, Animacion>();
			Rectangle coordenadasCorrer[]= {
					new Rectangle(41, 139, 15,20),
					new Rectangle(141,139, 15,20),
					new Rectangle(241,139, 15,20),
					new Rectangle(341,139, 15,20),
					new Rectangle(441,139, 15,20),
					new Rectangle(541,139, 15,20),
					new Rectangle(641,139, 15,20)
			};
			
			
			Animacion animacionCorrer = new Animacion("correr",coordenadasCorrer,0.05);
			animaciones.put("correr",animacionCorrer);
			
			Rectangle coordenadasDescanso[] = {
					new Rectangle(41, 39, 15,20),
					new Rectangle(141,39, 15,20),
					new Rectangle(241,39, 15,20),
					new Rectangle(341,39, 15,20),
					new Rectangle(441,39, 15,20),
					new Rectangle(541,39, 15,20)
			};
			Animacion animacionDescanso = new Animacion("descanso",coordenadasDescanso,0.2);
			animaciones.put("descanso",animacionDescanso);
	}
	

	public void verificarColisionesItem(Item item) {
		if (getHitbox().intersects(item.obtenerRectangulo().getBoundsInLocal())) {
				//System.out.println("Estan colisionando");
				if (!item.isCapturado()){
					if (item.getIndiceImagen().equals("item")){
						this.vidas++;
						aumentarPuntuacion(50);
						item.setCapturado(true);
					}else if (item.getIndiceImagen().equals("itemTrampa")){
						this.vidas--;
						disminuirPuntuacion(50);
						item.setCapturado(true);
					}
				}
				
		}
	}

	public void mostrarHitbox(GraphicsContext g) {
		g.setStroke(Color.RED);

		g.strokeRect(
			hitbox.getX(),
			hitbox.getY(),
			hitbox.getWidth(),
			hitbox.getHeight()
		);
	}

	public void datosJugador(GraphicsContext graficos) {
		graficos.setFill(Color.CYAN);
		graficos.setFont(Font.font("Menlo", FontWeight.BOLD, 18));
		graficos.fillText("JUGADOR: " + nombre, 20, 20);
		graficos.fillText("VIDAS: " + vidas,20,40);
		graficos.fillText("PUNTUACION: " + puntuacion,20,60);
	}

	public Proyectil disparar() {
		if (tiempoDisparo <= 0) {
			tiempoDisparo = intervaloDisparo;
			double posicionX = x + (this.anchoImagen / 2) - 16;
			double posicionY = y - 32;
			return new Proyectil((int)posicionX,(int)posicionY,imagenProyectil);
		}
		return null;
	}


	public void actualizarDisparo(double tiempo) {
		if (tiempoDisparo > 0) {
			tiempoDisparo -= tiempo;
		}
	}

	public void recibirDanio(int cantidad) {
        vidas =  vidas - cantidad;
		disminuirPuntuacion(25);
    }

	public boolean derrotado(){
		return vidas<=0;
	}

	public void aumentarPuntuacion(int cantidad) {
		this.puntuacion += cantidad;
	}

	public void disminuirPuntuacion(int cantidad) {
		this.puntuacion -= cantidad;

		if (this.puntuacion < 0) {
			this.puntuacion = 0;
		}
	}
}


