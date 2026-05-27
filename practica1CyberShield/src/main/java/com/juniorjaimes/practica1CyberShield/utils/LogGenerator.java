package com.juniorjaimes.practica1CyberShield.utils;

import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Component
public class LogGenerator {

    private final List<String> errorCodes = List.of("ERR_SQL_INJ", "ERR_DOS_ATTACK",
            "ERR_XSS_DETECT","ERR_MALWARE_BLOCKED", "SUCCESS", "ERR_AUTH_FAIL");
    private final Random random = new Random();

    public void generateTestData(String filePath, int linesCount) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (int i = 0; i < linesCount; i++) {
                // Inyectar intencionalmente un 5% de líneas corruptas para probar la resiliencia
                if (random.nextInt(100) < 5) {
                    if (random.nextBoolean()) {
                        writer.println("!!!LINEA_MUTADA_CORRUPTA_SIN_ESTRUCTURA_DE_CORCHETES!!!");
                    } else {
                        writer.println(""); // Línea vacía maliciosa
                    }
                } else {
                    // Registro de telemetría válido estándar
                    String randomCode = errorCodes.get(random.nextInt(errorCodes.size()));
                    writer.println("2026-05-24 12:00:00 [" + randomCode + "] Petición entrante analizada.");
                }
            }
        } catch (IOException e) {
            System.err.println("Error generando telemetría de prueba: " + e.getMessage());
        }
    }
}

