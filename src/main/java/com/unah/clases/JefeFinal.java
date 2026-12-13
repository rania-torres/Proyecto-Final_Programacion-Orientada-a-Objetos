package com.unah.clases;

import java.util.ArrayList;
import java.util.HashMap;
import javafx.scene.shape.Rectangle;

public class JefeFinal extends Enemigo {

    private HashMap<String, Animacion> animaciones;
    private String animacionActual;

    private double tiempoAnimacion = 0;

    private boolean atacando = false;
    private double rangoAtaque = 70;
    private double duracionAtaque = 1.2;
    private double tiempoAnimacionAtaque = 0;
    private double momentoImpacto = 0.6;
    private boolean damageAplicado = false;

    public JefeFinal(double x, double y, String indiceImagen, int velocidad, String animacionActual) {

        super(x, y, indiceImagen, velocidad, 20, 2, 2);

        this.animacionActual = animacionActual;
        this.intervaloAtaque = 1.5;

        inicializarAnimaciones();
        actualizarAnimacion(0);
    }

    public String getAnimacionActual() {
        return animacionActual;
    }

    public void setAnimacionActual(String animacionActual) {
        this.animacionActual = animacionActual;
    }

    public boolean isAtacando() {
        return atacando;
    }

    public double getRangoAtaque() {
        return rangoAtaque;
    }

    public void setRangoAtaque(double rangoAtaque) {
        this.rangoAtaque = rangoAtaque;
    }

    public void inicializarAnimaciones() {
        animaciones = new HashMap<String, Animacion>();

        Rectangle coordenadasCorrer[] = {

            new Rectangle(43, 142, 25, 20),
            new Rectangle(143, 142, 25, 20),
            new Rectangle(243, 142, 25, 20),
            new Rectangle(343, 142, 25, 20),
            new Rectangle(443, 142, 25, 20),
            new Rectangle(543, 142, 25, 20),
            new Rectangle(643, 142, 25, 20),
            new Rectangle(743, 142, 25, 20)
        };

        Animacion animacionCorrer = new Animacion("correr", coordenadasCorrer, 0.15);
        animaciones.put("correr", animacionCorrer);

        Rectangle coordenadasAtacar[] = {
            new Rectangle(43, 241, 23, 20),
            new Rectangle(143, 237, 23, 20),
            new Rectangle(235, 232, 23, 26),
            new Rectangle(344, 235, 29, 30),
            new Rectangle(444, 241, 32, 23),
            new Rectangle(544, 242, 30, 23)
        };

        Animacion animacionAtacar = new Animacion("atacar", coordenadasAtacar, 0.2);
        animaciones.put("atacar", animacionAtacar);

        Rectangle coordenadasDescanso[] = {
					new Rectangle(43, 39, 25,20),
					new Rectangle(143,39, 25,20),
					new Rectangle(243,39, 25,20),
					new Rectangle(343,39, 25,20),
					new Rectangle(443,39, 25,20),
					new Rectangle(543,39, 25,20)
			};
			Animacion animacionDescanso = new Animacion("descanso",coordenadasDescanso,0.2);
			animaciones.put("descanso",animacionDescanso);
    }


    public void actualizarAnimacion(double t) {
        Rectangle coordenadasActuales = animaciones.get(animacionActual).calcularFrame(t);
        this.xImagen = (int) coordenadasActuales.getX();
        this.yImagen = (int) coordenadasActuales.getY();
        this.anchoImagen = coordenadasActuales.getWidth();
        this.altoImagen = coordenadasActuales.getHeight();
        actualizarHitbox();
    }

    public double calcularDistancia(JugadorAnimado jugador) {
        double diferenciaX = (jugador.getX() + jugador.getAncho() / 2) - (x + getAncho() / 2);
        double diferenciaY = (jugador.getY() + jugador.getAlto() / 2) - (y + getAlto() / 2);
        return Math.hypot(diferenciaX, diferenciaY);
    }


    public void mover(JugadorAnimado jugador, ArrayList<Tile> tiles, double deltaTime) {
        if (!atacando) {
            if (calcularDistancia(jugador) > rangoAtaque) {
                animacionActual = "correr";
                perseguir(jugador, tiles, deltaTime);
            } else {
                animacionActual = "descanso";
            }
        }
    }

    @Override
    public void atacar(JugadorAnimado jugador) {
        if (!atacando && tiempoAtaque <= 0 && calcularDistancia(jugador) <= rangoAtaque) {
            atacando = true;
            animacionActual = "atacar";
            tiempoAnimacionAtaque = 0;
            damageAplicado = false;
        }
    }


    public void verificarAtaque(JugadorAnimado jugador, double deltaTime) {

    if (atacando) {
        tiempoAnimacionAtaque += deltaTime;

        if (tiempoAnimacionAtaque >= momentoImpacto && !damageAplicado) {
            if (calcularDistancia(jugador) <= rangoAtaque) {
                jugador.recibirDanio(damage);
            }
            damageAplicado = true;
        }

        if (tiempoAnimacionAtaque >= duracionAtaque) {
            atacando = false;
            tiempoAnimacionAtaque = 0;
            tiempoAtaque = intervaloAtaque;
            animacionActual = "descanso";
            tiempoAnimacion = 0;
        }
    }
}

    @Override
    public void actualizar(JugadorAnimado jugador, ArrayList<Tile> tiles, double deltaTime) {
        if (derrotado()) {
            return;
        }

        if (tiempoAtaque > 0) {
            tiempoAtaque -= deltaTime;
        }

        if (!atacando) {
            mover(jugador, tiles, deltaTime);
            atacar(jugador);
        }
        verificarAtaque(jugador, deltaTime);

        if (atacando) {
            actualizarAnimacion(tiempoAnimacionAtaque);
        } else {
            tiempoAnimacion += deltaTime;
            actualizarAnimacion(tiempoAnimacion);
        }
    }
}