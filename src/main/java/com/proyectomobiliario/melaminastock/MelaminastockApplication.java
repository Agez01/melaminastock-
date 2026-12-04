package com.proyectomobiliario.melaminastock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de MelaminaStock, el sistema de inventario de Proyecto Mobiliario S.A.C.
 * Arranca Spring Boot: servidor web, conexión a MySQL, seguridad y vistas Thymeleaf.
 */
@SpringBootApplication
public class MelaminastockApplication {

	/**
	 * Inicia la aplicación. Para la demostración se ejecuta con el perfil "demo".
	 *
	 * @param args argumentos de arranque
	 */
	public static void main(String[] args) {
		SpringApplication.run(MelaminastockApplication.class, args);
	}

}
