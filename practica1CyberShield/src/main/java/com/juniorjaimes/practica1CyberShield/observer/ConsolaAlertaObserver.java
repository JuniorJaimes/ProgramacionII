package com.juniorjaimes.practica1CyberShield.observer;

public class ConsolaAlertaObserver implements AlertaObserver {
    @Override
    public void actualizar(String codigo, int frecuencia) {
        System.err.println("¡ALERTA DE SEGURIDAD! El evento '" + codigo + "' ha superado las 50 apariciones críticas.");
    }
}