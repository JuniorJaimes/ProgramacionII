package com.juniorjaimes.practica1CyberShield;

import com.juniorjaimes.practica1CyberShield.service.LogProcessorService;
import com.juniorjaimes.practica1CyberShield.service.AuditPersistenceService;
import com.juniorjaimes.practica1CyberShield.service.LogFilterService; // Inyectamos el servicio de filtros
import com.juniorjaimes.practica1CyberShield.utils.LogGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class CyberShieldRunner implements CommandLineRunner {

    @Autowired
    private LogGenerator logGenerator;

    @Autowired
    private LogProcessorService logProcessorService;

    @Autowired
    private AuditPersistenceService auditPersistenceService;

    // AGREGAR ESTA INYECCIÓN para poder obtener las exclusiones dinámicas
    @Autowired
    private LogFilterService logFilterService;

    @Override
    public void run(String... args) throws Exception {
        // Dentro de CyberShieldRunner.java, reemplaza los prints finales por este indicador:

        System.out.println("\n=== [FASE 5: DESPLIEGUE DE INTERFAZ DE USUARIO INTERACTIVA] ===");
        System.out.println("[OK] Motor concurrente inicializado con éxito.");
        System.out.println("🌍 Servidor CyberShield activo. Abra en su navegador: http://localhost:8080");
        System.out.println("========================================================================\n");
    }
}