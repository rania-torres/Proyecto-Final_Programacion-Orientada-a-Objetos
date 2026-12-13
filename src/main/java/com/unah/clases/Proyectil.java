package com.unah.clases;

import com.unah.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Proyectil {
    private double x;
    private double y;
    private int ancho;
    private int alto;
    private int velocidad;
    private int damage;
    private String indiceImagen;
    
    public Proyectil(int x, int y, String indiceImagen) {
        this.x = x;
        this.y = y;
        this.ancho = 32;
        this.alto = 32;
        this.velocidad = 450;
        this.damage = 2;
        this.indiceImagen = indiceImagen;
    }

    public void actualizar(double deltaTime) {
        y -= velocidad * deltaTime;
    }

    public void pintar(GraphicsContext graficos) {
       graficos.drawImage(App.imagenes.get(indiceImagen),this.x, this.y, 32, 32);
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(this.x, this.y, ancho, alto);
    }

    //verificaciones del proyectil segun si salio o no de la pantallaxs 
    public boolean salio(double camaraY) {
        if (y + alto < 0) {
            return true;
        }
        if (y + alto < camaraY) {
            return true;
        }
        if (y > camaraY + App.ALTO_VENTANA) {
            return true;
        }
        return false;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getDamage() {
        return damage;
    }
    
}
