package com.unah.clases;

import com.unah.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Tile {
	private int x;
	private int y;
	//Parametros dentro de la imagen principal
	private int altoImagen;
	private int anchoImagen;
	private int xImagen;
	private int yImagen;
	private String indiceImagen;

	private boolean solid = false;

	
	public Tile(int tipoTile,int x, int y, String indiceImagen){
		this.x = x;
		this.y = y;
		this.indiceImagen = indiceImagen;

		switch(tipoTile){
			case 1:
				//árbol 
				this.altoImagen = 16;
				this.anchoImagen = 16;
				this.xImagen = 69;
				this.yImagen = 34;

				setSolid(true);
				break;
			case 2:
				//árbol B
				this.altoImagen = 16;
				this.anchoImagen = 16;
				this.xImagen = 51;
				this.yImagen = 34;

				setSolid(true);
				break;
			case 3:
				//arbusto
				this.altoImagen = 16;
				this.anchoImagen = 16;
				this.xImagen = 86;
				this.yImagen = 0;

				setSolid(true);
				break;
			case 4:
				//rocas
				this.altoImagen = 16;
				this.anchoImagen = 16;
				this.xImagen = 120;
				this.yImagen = 52;

				setSolid(false);
				break;
			case 5:
				//camino centro
				this.altoImagen = 16;
				this.anchoImagen = 16;
				this.xImagen = 17;
				this.yImagen = 34;

				setSolid(false);
				break;
			case 6:
				//camino izq
				this.altoImagen = 16;
				this.anchoImagen = 16;
				this.xImagen = 0;
				this.yImagen = 34;

				setSolid(false);
				break;
			case 7:
				//camino derech
				this.altoImagen = 16;
				this.anchoImagen = 16;
				this.xImagen = 34;
				this.yImagen = 34;

				setSolid(false);
				break;
			case 8:
				//cercado
				this.altoImagen = 16;
				this.anchoImagen = 16;
				this.xImagen = 188;
				this.yImagen = 67;

				setSolid(true);
				break;
		}
	}
	
	public int getX() {
		return x;
	}
	public void setX(int x) {
		this.x = x;
	}
	public int getY() {
		return y;
	}
	public void setY(int y) {
		this.y = y;
	}
	public int getAltoImagen() {
		return altoImagen;
	}
	public void setAltoImagen(int altoImagen) {
		this.altoImagen = altoImagen;
	}
	public int getAnchoImagen() {
		return anchoImagen;
	}
	public void setAnchoImagen(int anchoImagen) {
		this.anchoImagen = anchoImagen;
	}
	public int getxImagen() {
		return xImagen;
	}
	public void setxImagen(int xImagen) {
		this.xImagen = xImagen;
	}
	public int getyImagen() {
		return yImagen;
	}
	public void setyImagen(int yImagen) {
		this.yImagen = yImagen;
	}
	public String getIndiceImagen() {
		return indiceImagen;
	}
	public void setIndiceImagen(String indiceImagen) {
		this.indiceImagen = indiceImagen;
	}
	
	public boolean isSolid() {
		return solid;
	}

	public void setSolid(boolean solid) {
		this.solid = solid;
	}

	public void pintar(GraphicsContext graficos) {
			graficos.drawImage(
				App.imagenes.get(this.indiceImagen),
				this.xImagen, this.yImagen,
				this.anchoImagen, this.altoImagen,
				this.x, this.y,
				this.anchoImagen * 3, this.altoImagen * 3
			);
		
	}
	
	public Rectangle obtenerHitbox() {
    return new Rectangle(x, y, anchoImagen*3, altoImagen*3);
	}
	
}
