package com.example.ejercicio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * PUNTO DE ENTRADA de ParkyPro (módulo de control del parqueadero).
 *
 * @SpringBootApplication activa la configuración automática de Spring Boot y escanea
 * todo lo que esté en com.example.ejercicio y sus subpaquetes:
 *
 * Monolito modular:
 *   shared                -> lo común a todos los módulos
 *     config              -> seguridad (login, roles, contraseñas) y datos globales de las vistas
 *     util                -> ayudas de texto y de hora
 *   parqueadero           -> módulo del parqueadero
 *     controller          -> recibe las peticiones del navegador y elige la vista (templates/parqueadero)
 *     service             -> reglas del negocio (validaciones, cálculos)
 *     dao                 -> acceso a la base de datos (Spring Data JPA)
 *     domain              -> entidades = tablas de PostgreSQL
 *     dto                 -> objetos de formularios y de resumen (no son tablas)
 */
@SpringBootApplication
public class ProyectoApplication {

	// Arranca Spring y el servidor web embebido (Tomcat, puerto 8080 por defecto)
	public static void main(String[] args) {
		SpringApplication.run(ProyectoApplication.class, args);
	}

}