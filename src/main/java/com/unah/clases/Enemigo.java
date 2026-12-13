package com.unah.clases;

import java.util.ArrayList;

import com.unah.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Enemigo extends Personaje {

    protected int salud;
    protected int saludMaxima;
    protected int damage;
    protected int puntuacion;

    protected double tiempoAtaque = 0;
    protected double intervaloAtaque = 1.0;

    public Enemigo(){}

    public Enemigo(
            double x,
            double y,
            String indiceImagen,
            int velocidad,
            int salud,
            int damage,
            double escala) {

        super(x, y, indiceImagen, velocidad);

        this.salud = salud;
        this.saludMaxima = salud;
        this.damage = damage;
        this.escala = escala;

        Image imagen = App.imagenes.get(indiceImagen);

        this.xImagen = 0;
        this.yImagen = 0;

        this.anchoImagen = imagen.getWidth();
        this.altoImagen = imagen.getHeight();

        actualizarHitbox();
    }

    public int getSalud() {
        return salud;
    }

    public int getDamage() {
        return damage;
    }

    public void recibirDanio(int cantidad) {
        salud = Math.max(0, salud - cantidad);
    }

    public boolean derrotado() {
        return salud <= 0;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
    }

    public void perseguir(JugadorAnimado jugador, ArrayList<Tile> tiles, double deltaTime) {

        double diferenciaX = jugador.getX() + jugador.getAncho() / 2- (x + getAncho() / 2);
        double diferenciaY = jugador.getY() + jugador.getAlto() / 2 - (y + getAlto() / 2);
        double distancia = Math.hypot(diferenciaX, diferenciaY);

        if (distancia > 0) {
            double paso = Math.min(velocidad * 60 * deltaTime, distancia);
            double movimientoX = diferenciaX / distancia * paso;
            double movimientoY = diferenciaY / distancia * paso;

            if (diferenciaX < 0) {
                direccion = -1;
            } else if (diferenciaX > 0) {
                direccion = 1;
            }

            evitarColisiones(movimientoX, movimientoY, tiles);
        }
    }

    public void actualizar(JugadorAnimado jugador, ArrayList<Tile> tiles, double deltaTime) {

        if (derrotado()) {
            return;
        }

        tiempoAtaque = Math.max(0, tiempoAtaque - deltaTime);
        perseguir(jugador, tiles, deltaTime);
        atacar(jugador);
    }

    public void atacar(JugadorAnimado jugador) {

        if (tiempoAtaque <= 0 && hitbox.intersects(jugador.getHitbox().getBoundsInLocal())) {
            jugador.recibirDanio(damage);
            tiempoAtaque = intervaloAtaque;
        }
    }

    public void pintar(GraphicsContext graficos) {
        if (derrotado()) {
            return;
        }

        graficos.save();
        graficos.translate(x, y);

        if (direccion == -1) {
            graficos.translate(getAncho(), 0);
            graficos.scale(-1, 1);
        }

        graficos.drawImage(
            App.imagenes.get(indiceImagen),
            xImagen,
            yImagen,
            anchoImagen,
            altoImagen,
            0,
            0,
            getAncho(),
            getAlto()
        );

        graficos.restore();

        pintarBarraSalud(graficos);
    }

    public void pintarBarraSalud(GraphicsContext graficos) {
        double porcentaje = (double) salud / saludMaxima;
        graficos.setFill(Color.DARKRED);
        graficos.fillRect(x, y - 10, getAncho(), 5);
        graficos.setFill(Color.LIMEGREEN);
        graficos.fillRect(x, y - 10, getAncho() * porcentaje,5);
    }
}
