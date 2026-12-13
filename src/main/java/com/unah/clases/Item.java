package com.unah.clases;

import com.unah.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Item {

	private int x;
	private int y;
	private final double ANCHO = 32;
	private final double ALTO = 32;
	private String indiceImagen;
	private boolean capturado;

	public Item(int x, int y, String indiceImagen) {
		super();
		this.x = x;
		this.y = y;
		this.indiceImagen = indiceImagen;
	}

	public String getIndiceImagen() {
		return indiceImagen;
	}

	public void setIndiceImagen(String indiceImagen) {
		this.indiceImagen = indiceImagen;
	}


	public void pintar(GraphicsContext graficos) {
		if (!capturado){
			graficos.drawImage(App.imagenes.get(indiceImagen), 
				this.x, this.y, ANCHO, ALTO);
		}
		
	}
	
	public Rectangle obtenerRectangulo() {
		return new Rectangle(this.x, this.y, ANCHO, ALTO);
	}

	public boolean isCapturado() {
		return capturado;
	}

	public void setCapturado(boolean capturado) {
		this.capturado = capturado;
	}
}
