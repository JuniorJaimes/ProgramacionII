package com.juniorjaimes.practica1CyberShield.observer;

import java.util.ArrayList;
import java.util.List;

public class MonitorDeIncidentes {
    private final List<AlertaObserver> observadores = new ArrayList<>();

    public void registrarObserver(AlertaObserver observer) {
        this.observadores.add(observer);
    }

    /**
     * Evalúa la frecuencia actual de un incidente.
     * Si detecta un múltiplo exacto de 50 (50, 100, 150...), dispara la notificación.
     */
    public void evaluarIncidente(String codigo, int frecuencia) {
        if (frecuencia > 0 && frecuencia % 50 == 0) {
            notificarObservers(codigo, frecuencia);
        }
    }

    private void notificarObservers(String codigo, int frecuencia) {
        for (AlertaObserver observer : observadores) {
            observer.actualizar(codigo, frecuencia);
        }
    }
}