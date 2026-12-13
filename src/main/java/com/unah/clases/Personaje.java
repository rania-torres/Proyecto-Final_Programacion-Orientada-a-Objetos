package com.unah.clases;

import java.util.ArrayList;

import com.unah.App;

import javafx.scene.shape.Rectangle;

public abstract class Personaje {
    protected double x;
    protected double y;
    protected String indiceImagen;
    protected int velocidad;
    protected int direccion = 1;

    protected int xImagen;
    protected int yImagen;
    protected double anchoImagen;
    protected double altoImagen;
    protected double escala = 2;
    

    protected Rectangle hitbox;

    public Personaje() {
        inicializarHitbox();
    }

    public Personaje(double x, double y, String indiceImagen, int velocidad) {
        this.x = x;
        this.y = y;
        this.indiceImagen = indiceImagen;
        this.velocidad = velocidad;

        inicializarHitbox();
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public String getIndiceImagen() {
        return indiceImagen;
    }

    public void setIndiceImagen(String indiceImagen) {
        this.indiceImagen = indiceImagen;
    }

    public int getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(int velocidad) {
        this.velocidad = velocidad;
    }

    public int getDireccion() {
        return direccion;
    }

    public void setDireccion(int direccion) {
        this.direccion = direccion;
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

    public double getAnchoImagen() {
        return anchoImagen;
    }

    public void setAnchoImagen(double anchoImagen) {
        this.anchoImagen = anchoImagen;
    }

    public double getAltoImagen() {
        return altoImagen;
    }

    public void setAltoImagen(double altoImagen) {
        this.altoImagen = altoImagen;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public void setHitbox(Rectangle hitbox) {
        this.hitbox = hitbox;
    }

    public double getEscala() {
        return escala;
    }

    public void setEscala(double escala) {
        this.escala = escala;
        actualizarHitbox();
    }

    public double getAncho() {
    return anchoImagen * escala;
}

    public double getAlto() {
        return altoImagen * escala;
    }

    public void inicializarHitbox() {
        hitbox = new Rectangle();
        actualizarHitbox();
    }

    public void actualizarHitbox() {
        hitbox.setX(x);
        hitbox.setY(y);
        hitbox.setWidth(getAncho());
        hitbox.setHeight(getAlto());
    }
    
    public boolean verificarColisionesTiles(ArrayList<Tile> tiles) {

        for (Tile tile : tiles) {

            if (tile.isSolid()) {

                if (getHitbox().intersects(tile.obtenerHitbox().getBoundsInLocal())) {
                    return true;
                }
            }
        }
        return false;
    }

    public void verificarBordes() {
		double anchoJugador = anchoImagen * 2;
		double altoJugador = altoImagen * 2;

		if (x < 0) {x = 0;}
		if (x + anchoJugador > App.ANCHO_MAPA) {
			x = App.ANCHO_MAPA - anchoJugador;
		}
		if (y < 0) {y = 0;}
		if (y + altoJugador > App.ALTO_MAPA) {
			y = App.ALTO_MAPA - altoJugador;
		}

		actualizarHitbox();
	}

    public void evitarColisiones(double movimientoX, double movimientoY, ArrayList<Tile> tiles) {
        double xInicial = x;
        double yInicial = y;

        x += movimientoX;
        actualizarHitbox();

        if (verificarColisionesTiles(tiles)) {
            x = xInicial;
            actualizarHitbox();
        }

        y += movimientoY;
        actualizarHitbox();

        if (verificarColisionesTiles(tiles)) {
            y = yInicial;
            actualizarHitbox();
        }

        verificarBordes();
    }

    }
