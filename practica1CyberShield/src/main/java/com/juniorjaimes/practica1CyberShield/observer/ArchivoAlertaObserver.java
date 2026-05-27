package com.juniorjaimes.practica1CyberShield.observer;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

public class ArchivoAlertaObserver implements AlertaObserver {
    private static final String HISTORIC_FILE = "incidentes_criticos.log";

    @Override
    public void actualizar(String codigo, int frecuencia) {
        // Se abre en modo "append" (true) para no borrar alertas previas
        try (PrintWriter writer = new PrintWriter(new FileWriter(HISTORIC_FILE, true))) {
            writer.println("¡ALERTA DE SEGURIDAD! El evento '" + codigo + "' ha superado las 50 apariciones críticas. (Frecuencia actual: " + frecuencia + ")");
        } catch (IOException e) {
            System.err.println("[FALLO OBSERVER] No se pudo escribir en el histórico de alertas: " + e.getMessage());
        }
    }
}