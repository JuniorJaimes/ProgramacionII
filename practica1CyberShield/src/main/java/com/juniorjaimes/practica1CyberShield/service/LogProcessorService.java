package com.juniorjaimes.practica1CyberShield.service;

import com.juniorjaimes.practica1CyberShield.model.LogEntry;
import com.juniorjaimes.practica1CyberShield.observer.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LogProcessorService {

    private final ConcurrentHashMap<String, Integer> errorFrequency = new ConcurrentHashMap<>();
    private final AtomicInteger corruptLinesCounter = new AtomicInteger(0);
    private final MonitorDeIncidentes monitor = new MonitorDeIncidentes();

    private volatile boolean pausado = false;

    private final List<String> alertasWeb = new CopyOnWriteArrayList<>();

    @Autowired
    private LogFilterService logFilterService;

    @Autowired
    private AuditPersistenceService auditPersistenceService; // Inyectado para la carga automática inicial

    @PostConstruct
    public void initSecurityMonitor() {
        monitor.registrarObserver(new ConsolaAlertaObserver());
        monitor.registrarObserver(new ArchivoAlertaObserver());

        monitor.registrarObserver((codigo, frecuencia) -> {
            alertasWeb.add("[" + LocalDateTime.now().toLocalTime() + "] ¡ALERTA CRÍTICA! El evento '" + codigo + "' alcanzó " + frecuencia + " apariciones.");
        });

        // ========================================================
        // 🔥 REQUISITO ESTRICTO UNET: CARGA AUTOMÁTICA AL INICIAR
        // ========================================================
        try {
            AuditPersistenceService.DeserializationResult backup = auditPersistenceService.loadAuditReport();
            if (backup != null) {
                if (backup.incidentReport() != null) {
                    this.errorFrequency.putAll(backup.incidentReport());
                }
                if (backup.excludedCodes() != null) {
                    logFilterService.setExcludedCodes(backup.excludedCodes());
                }
                System.out.println("[UNET-AUTOCARGA] Respaldo previo detectado e inyectado con éxito al levantar el servidor.");
            }
        } catch (Exception e) {
            System.err.println("[UNET-AUTOCARGA] No se pudo procesar el archivo inicial: " + e.getMessage());
        }
    }

    public void reiniciarSimulacion() {
        this.pausado = false;
        errorFrequency.clear();
        corruptLinesCounter.set(0);
        alertasWeb.clear();
    }

    public void processLogs(List<String> filePaths) {
        this.pausado = false;
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            filePaths.forEach(path -> {
                executor.submit(() -> {
                    readAndCountErrors(path);
                });
            });
        }
    }

    private void readAndCountErrors(String path) {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = reader.readLine()) != null) {

                while (pausado) {
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }

                try {
                    Thread.sleep(1);

                    String errorCode = extractCode(line);

                    if (errorCode != null && logFilterService.isValideIncident(errorCode)) {
                        String level = logFilterService.isCriticalAuthFailure(errorCode) ? "CRITICAL" : "WARNING";

                        LogEntry entry = new LogEntry(LocalDateTime.now().toString(), level, errorCode.trim(), "Análisis paralelo.");

                        // Suma de forma concurrente acumulando encima del estado actual de la RAM
                        int nuevaFrecuencia = errorFrequency.merge(entry.errorCode(), 1, Integer::sum);

                        monitor.evaluarIncidente(entry.errorCode(), nuevaFrecuencia);
                    }
                } catch (Exception e) {
                    corruptLinesCounter.incrementAndGet();
                }
            }
        } catch (IOException e) {
            System.err.println("Error abriendo origen: " + path);
        }
    }

    private String extractCode(String line) {
        if (line == null || line.trim().isEmpty()) throw new IllegalArgumentException();
        return line.substring(line.indexOf("[") + 1, line.indexOf("]"));
    }

    public Map<String, Integer> getResults() { return errorFrequency; }
    public int getCorruptLinesCount() { return corruptLinesCounter.get(); }
    public List<String> getAlertasWeb() { return alertasWeb; }

    /**
     * Sincroniza de forma acumulativa y segura la estructura centralizada
     * sin destruir destructivamente los hilos en ejecución.
     */
    public void cargarResultadosPrevios(Map<String, Integer> datosRespaldados) {
        if (datosRespaldados != null) {
            // Usamos merge para acumular consistentemente en lugar de un clear() destructivo
            datosRespaldados.forEach((codigo, frecuencia) -> {
                this.errorFrequency.merge(codigo, frecuencia, Integer::max);
            });
            System.out.println("[RAM] Estructura centralizada 'errorFrequency' sincronizada consistentemente.");
        }
    }

    public void pausarProcesamiento() {
        this.pausado = true;
        System.out.println("[CONCURRENCIA] Simulación pausada. Hilos retenidos.");
    }

    public void reanudarProcesamiento() {
        this.pausado = false;
        System.out.println("[CONCURRENCIA] Simulación reanudada. Hilos liberados.");
    }
}