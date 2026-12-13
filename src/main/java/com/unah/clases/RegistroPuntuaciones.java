package com.unah.clases;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;
import javafx.scene.control.Alert;

public class RegistroPuntuaciones {

    private String nombreArchivo = "puntuaciones.txt";
    private ArrayList<String> puntuaciones;
    private int limitePuntuaciones = 10;

    public RegistroPuntuaciones() {
        puntuaciones = new ArrayList<String>();
    }

    public void cargarPuntuaciones() throws IOException {
        puntuaciones.clear();
        File archivo = new File(nombreArchivo);

        if (!archivo.exists()) {
            return;
        }

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;

            while ((linea = lector.readLine()) != null) {
                String datos[] = linea.split(";", 2);
                if (datos.length == 2) {
                    try {
                        Integer.parseInt(datos[1]);
                        puntuaciones.add(linea);
                    } catch (NumberFormatException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        ordenarPuntuaciones();
    }

    public int obtenerPuntos(String registro) {
        String datos[] = registro.split(";", 2);
        return Integer.parseInt(datos[1]);
    }

    public void ordenarPuntuaciones() {
        for (int i = 0; i < puntuaciones.size() - 1; i++) {
            for (int j = 0; j < puntuaciones.size() - 1 - i; j++) {

                int puntosActuales = obtenerPuntos(
                    puntuaciones.get(j)
                );

                int puntosSiguientes = obtenerPuntos(
                    puntuaciones.get(j + 1)
                );

                if (puntosActuales < puntosSiguientes) {
                    String auxiliar = puntuaciones.get(j);
                    puntuaciones.set(j, puntuaciones.get(j + 1));
                    puntuaciones.set(j + 1, auxiliar);
                }
            }
        }

        while (puntuaciones.size() > limitePuntuaciones) {
            puntuaciones.remove(puntuaciones.size() - 1);
        }
    }

    public boolean verificarPuntuacion(int puntos) {

        if (puntuaciones.size() < limitePuntuaciones) {
            return true;
        }

        int menorPuntuacion = obtenerPuntos(puntuaciones.get(puntuaciones.size() - 1));
        return puntos > menorPuntuacion;
    }

    public void guardarPuntuaciones() throws IOException {

        ordenarPuntuaciones();

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(nombreArchivo))) {
            for (String registro : puntuaciones) {
                escritor.write(registro);
                escritor.newLine();
            }
        }
    }

    public void registrarPuntuacion(int puntos, String nombreJugador) {

        try {
            cargarPuntuaciones();

            if (verificarPuntuacion(puntos)) {
                String nombre = nombreJugador.replace(";", " ").replace("\n", " ").replace("\r", " ");
                puntuaciones.add(nombre + ";" + puntos);
                guardarPuntuaciones();

                Alert alerta = new Alert(Alert.AlertType.INFORMATION);
                alerta.setTitle("Nueva puntuacion");
                alerta.setHeaderText("Has conseguido una de las 10 mejores puntuaciones");
                alerta.setContentText("Jugador: " + nombreJugador + "\nPuntuacion: " + puntos + "\n\nPuntuacion guardada correctamente.");
                alerta.show();
            }

        } catch (IOException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error");
            alerta.setHeaderText("No se pudo guardar la puntuacion");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }
}