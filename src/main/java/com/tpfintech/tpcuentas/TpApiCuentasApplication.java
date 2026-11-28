// Diplomatura en Desarrollo de Software FinTech: IA y Microservicios -----------------------------------
// Clase 14 - Trabajo Práctico: Api REST de gestión de Cuentas y Usuarios -------------------------------
// Profesor: Nicolás Ramos ------------------------------------------------------------------------------
// Alumno: Gastón Ariel Ocampo --------------------------------------------------------------------------
// Fecha de Entrega: 21-10-2026 -------------------------------------------------------------------------

package com.tpfintech.tpcuentas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

// Habilito Spring Boot, el descubrimiento de servicios y los clientes Feign.
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class TpApiCuentasApplication {

    public static void main(String[] args) {
        SpringApplication.run(TpApiCuentasApplication.class, args);

        // Muestro accesos útiles para facilitar las pruebas.
        System.out.println();
        System.out.println("==================================================================");
        System.out.println("  TP API FINTECH - API REST de usuarios y cuentas bancarias");
        System.out.println("  App:      \thttp://localhost:8081/usuarios");
        System.out.println("  Swagger:  \thttp://localhost:8081/swagger-ui/index.html");
        System.out.println("==================================================================");
        System.out.println();
    }
}
