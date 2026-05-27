package com.juniorjaimes.practica1CyberShield.service;

import org.springframework.stereotype.Service;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LogFilterService {

    // Cambiamos a un Set respaldado por ConcurrentHashMap para que sea Thread-Safe
    private final Set<String> excludedCodes = ConcurrentHashMap.newKeySet();

    private static final String CRITICAL_AUTH_FAIL = "ERR_AUTH_FAIL";

    public LogFilterService() {
        // Inicialización por defecto en caso de que no exista un archivo de respaldo previo
        this.excludedCodes.addAll(Set.of("SUCCESS", "INFO", "DEBUG"));
    }

    public boolean isValideIncident(String errorCode) {
        if (errorCode == null) {
            return false;
        }
        return !excludedCodes.contains(errorCode.trim());
    }

    public boolean isCriticalAuthFailure(String errorCode) {
        return CRITICAL_AUTH_FAIL.equals(errorCode != null ? errorCode.trim() : "");
    }

    // Métodos getter y setter para la sincronización con la persistencia binaria
    public Set<String> getExcludedCodes() {
        return this.excludedCodes;
    }

    public void setExcludedCodes(Set<String> newExclusions) {
        this.excludedCodes.clear();
        if (newExclusions != null) {
            this.excludedCodes.addAll(newExclusions);
        }
    }
}