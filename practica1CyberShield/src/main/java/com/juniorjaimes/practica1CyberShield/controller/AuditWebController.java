package com.juniorjaimes.practica1CyberShield.controller;

import com.juniorjaimes.practica1CyberShield.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Controller
public class AuditWebController {

    @Autowired
    private LogProcessorService logProcessorService;
    @Autowired
    private AuditPersistenceService auditPersistenceService;
    @Autowired
    private LogFilterService logFilterService;

    @GetMapping("/")
    public String dashboard(Model model) {
        // Carga inicial (Llegará poblada automáticamente gracias al @PostConstruct del Service)
        model.addAttribute("frecuencias", logProcessorService.getResults());
        model.addAttribute("corruptas", logProcessorService.getCorruptLinesCount());
        return "index";
    }

    /**
     * API para iniciar la simulación en un hilo de fondo para que no congele el navegador
     */
    @PostMapping("/api/iniciar-monitoreo")
    @ResponseBody
    public Map<String, String> iniciarMonitoreo() {
        // ⚠️ REQUISITO ESTRICTO UNET: Comentamos el reinicio para permitir que la simulación
        // continúe actualizando las frecuencias sobre el estado previamente cargado.
        // logProcessorService.reiniciarSimulacion();

        List<String> servidores = List.of(
                "servidor1.log", "servidor2.log", "servidor3.log",
                "servidor4.log", "servidor5.log", "servidor6.log"
        );

        // Se ejecuta en un hilo separado para que el controlador responda "OK" de inmediato
        Thread.ofVirtual().start(() -> logProcessorService.processLogs(servidores));

        return Map.of("status", "started");
    }

    /**
     * API que JS llamará constantemente (Polling) para obtener los números cambiantes
     */
    @GetMapping("/api/metricas-vuelo")
    @ResponseBody
    public Map<String, Object> obtenerMetricasVuelo() {
        return Map.of(
                "frecuencias", logProcessorService.getResults(),
                "corruptas", logProcessorService.getCorruptLinesCount(),
                "alertas", logProcessorService.getAlertasWeb()
        );
    }

    /**
     * API del Menú Interactivo para consultar la frecuencia de un código específico
     */
    @GetMapping("/api/consultar")
    @ResponseBody
    public Map<String, Object> consultarFrecuencia(@RequestParam("codigo") String codigo,
                                                   @RequestHeader(value = "X-Audit-Token", required = false) String token) {

        if (token == null || !token.equals("CS-SECURE-BOARD-2026-XYZ")) {
            return Map.of(
                    "status", "error",
                    "message", "Bloqueo perimetral: Token de auditoría inválido o ausente."
            );
        }

        String codigoLimpio = codigo.trim().toUpperCase();

        if (logFilterService.getExcludedCodes().contains(codigoLimpio)) {
            return Map.of(
                    "status", "excluded",
                    "codigo", codigoLimpio,
                    "frecuencia", 0
            );
        }

        Map<String, Integer> mapaFrecuencias = logProcessorService.getResults();
        int frecuencia = mapaFrecuencias.getOrDefault(codigoLimpio, 0);

        return Map.of(
                "status", "success",
                "codigo", codigoLimpio,
                "frecuencia", frecuencia
        );
    }

    /**
     * API para pausar/retener el procesamiento multi-hilo en el backend
     */
    @PostMapping("/api/pausar")
    @ResponseBody
    public Map<String, Object> pausarSimulacion(@RequestHeader(value = "X-Audit-Token", required = false) String token) {
        if (token == null || !token.equals("CS-SECURE-BOARD-2026-XYZ")) {
            return Map.of("status", "error", "message", "Acceso denegado");
        }

        logProcessorService.pausarProcesamiento();

        return Map.of(
                "status", "success",
                "message", "Hilos retenidos exitosamente en el backend."
        );
    }

    /**
     * API para Serializar el estado actual (Guardar a archivo binario de forma segura)
     */
    @PostMapping("/api/serializar")
    @ResponseBody
    public Map<String, Object> serializarEstado(@RequestHeader(value = "X-Audit-Token", required = false) String token) {
        if (token == null || !token.equals("CS-SECURE-BOARD-2026-XYZ")) {
            return Map.of("status", "error", "message", "Bloqueo perimetral: Token de auditoría inválido o ausente.");
        }

        try {
            Map<String, Integer> frecuenciasActuales = logProcessorService.getResults();
            java.util.Set<String> exclusiones = new java.util.HashSet<>(logFilterService.getExcludedCodes());

            auditPersistenceService.saveAuditReport(frecuenciasActuales, exclusiones);

            return Map.of(
                    "status", "success",
                    "message", "Estado salvado correctamente en respaldo_logs.dat"
            );
        } catch (Exception e) {
            return Map.of(
                    "status", "error",
                    "message", "Error interno al serializar: " + e.getMessage()
            );
        }
    }

    /**
     * API para limpiar por completo la memoria RAM del sistema (ConcurrentHashMap y alertas)
     */
    @PostMapping("/api/limpiar")
    @ResponseBody
    public Map<String, Object> limpiarTodo(@RequestHeader(value = "X-Audit-Token", required = false) String token) {
        if (token == null || !token.equals("CS-SECURE-BOARD-2026-XYZ")) {
            return Map.of("status", "error", "message", "Bloqueo perimetral: Token de auditoría inválido o ausente.");
        }

        logProcessorService.reiniciarSimulacion();
        System.out.println("[SISTEMA] Solicitud de limpieza ejecutada. Memoria RAM vaciada.");

        return Map.of(
                "status", "success",
                "message", "Estructura ConcurrentHashMap limpia en Java."
        );
    }

    /**
     * API para Deserializar el estado (Cargar y propagar el archivo binario a la RAM)
     */
    @PostMapping("/api/cargar")
    @ResponseBody
    public Map<String, Object> deserializarEstado(@RequestHeader(value = "X-Audit-Token", required = false) String token) {
        if (token == null || !token.equals("CS-SECURE-BOARD-2026-XYZ")) {
            return Map.of("status", "error", "message", "Bloqueo perimetral: Token de auditoría inválido o ausente.");
        }

        AuditPersistenceService.DeserializationResult backup = auditPersistenceService.loadAuditReport();

        if (backup == null) {
            return Map.of(
                    "status", "error",
                    "message", "No se encontró el archivo respaldo_logs.dat o está corrupto."
            );
        }

        Map<String, Integer> frecuenciasRespaldadas = backup.incidentReport();

        if (frecuenciasRespaldadas != null) {
            logProcessorService.cargarResultadosPrevios(frecuenciasRespaldadas);
        }

        return Map.of(
                "status", "success",
                "message", "Estado restaurado con éxito. " + frecuenciasRespaldadas.size() + " códigos cargados."
        );
    }

    @PostMapping("/reporte")
    public String generarReporteTexto(Model model) {
        return "redirect:/";
    }

    @PostMapping("/salir")
    public String finalizarYSalvar() {
        auditPersistenceService.saveAuditReport(logProcessorService.getResults(), logFilterService.getExcludedCodes());
        return "shutdown";
    }
}