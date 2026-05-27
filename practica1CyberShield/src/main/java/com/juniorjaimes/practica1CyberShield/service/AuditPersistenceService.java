package com.juniorjaimes.practica1CyberShield.service;

import org.springframework.stereotype.Service;
import java.io.*;
import java.util.Map;
import java.util.Set;

@Service
public class AuditPersistenceService {

    private static final String REPORT_FILE_PATH = "respaldo_logs.dat";

    /**
     * Serializa secuencialmente el mapa de incidentes y el conjunto de exclusiones exigido por la UNET.
     */
    public void saveAuditReport(Map<String, Integer> incidentReport, Set<String> excludedCodes) {
        System.out.println("\n========================================================");
        System.out.println("[LOGGER-SERIALIZAR] 💾 INICIANDO VOLCADO A DISCO...");
        System.out.println("========================================================");

        // Auditamos el contenido exacto de la RAM antes de escribir
        if (incidentReport == null || incidentReport.isEmpty()) {
            System.out.println("[LOGGER] Alerta: El mapa de incidentes está VACÍO.");
        } else {
            System.out.println("[LOGGER] Inventario de lo que se va a guardar en '" + REPORT_FILE_PATH + "':");
            incidentReport.forEach((codigo, frecuencia) -> {
                System.out.println("   -> " + codigo + " : " + frecuencia);
            });
        }
        System.out.println("[LOGGER] Cantidad de códigos excluidos a salvar: " + (excludedCodes != null ? excludedCodes.size() : 0));

        try (FileOutputStream fileOut = new FileOutputStream(REPORT_FILE_PATH);
             ObjectOutputStream objectOut = new ObjectOutputStream(fileOut)) {

            // 1. Serializamos el mapa global de frecuencias
            objectOut.writeObject(incidentReport);

            // 2. Serializamos el conjunto de códigos excluidos (Requisito Estricto 3)
            objectOut.writeObject(excludedCodes);

            System.out.println("[OK] ¡Escritura binaria completada con éxito en el archivo físico!");

        } catch (IOException e) {
            System.err.println("[FALLO DE HARDWARE] No se pudo escribir el respaldo binario: " + e.getMessage());
        }
        System.out.println("========================================================\n");
    }

    /**
     * Intenta leer el archivo 'respaldo_logs.dat' al iniciar la aplicación.
     * Si no existe, retorna null de forma segura para indicar una ejecución limpia.
     */
    @SuppressWarnings("unchecked")
    public DeserializationResult loadAuditReport() {
        File file = new File(REPORT_FILE_PATH);

        if (!file.exists()) {
            System.out.println("[PERSISTENCIA] No se detectó un respaldo previo ('" + REPORT_FILE_PATH + "'). Iniciando auditoría limpia.");
            return null;
        }

        System.out.println("\n========================================================");
        System.out.println("[LOGGER-DESERIALIZAR] 🔄 LEYENDO ARCHIVO BINARIO...");
        System.out.println("========================================================");

        try (FileInputStream fileIn = new FileInputStream(file);
             ObjectInputStream objectIn = new ObjectInputStream(fileIn)) {

            // Deserializamos en el mismo orden secuencial en que se escribió
            Map<String, Integer> incidentReport = (Map<String, Integer>) objectIn.readObject();
            Set<String> excludedCodes = (Set<String>) objectIn.readObject();

            System.out.println("[OK] Lectura de archivo exitosa. Contenido recuperado:");
            if (incidentReport != null) {
                incidentReport.forEach((codigo, frecuencia) -> {
                    System.out.println("   -> [RECUPERADO] " + codigo + " : " + frecuencia);
                });
            }

            System.out.println("[LOGGER] Códigos excluidos recuperados con éxito.");
            System.out.println("========================================================\n");

            return new DeserializationResult(incidentReport, excludedCodes);

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[FALLO RESILIENCIA] El archivo de respaldo está corrupto o es incompatible: " + e.getMessage());
            System.err.println("[RESILIENCIA] Omitiendo archivo dañado para evitar corromper la memoria del sistema.");
            return null;
        }
    }

    /**
     * Clase interna Record tipo DTO para empaquetar el resultado doble de la deserialización.
     */
    public record DeserializationResult(Map<String, Integer> incidentReport, Set<String> excludedCodes) {}
}