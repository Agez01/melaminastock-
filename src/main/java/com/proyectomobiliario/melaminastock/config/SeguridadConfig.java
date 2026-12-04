package com.proyectomobiliario.melaminastock.config;

import jakarta.servlet.DispatcherType;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/**
 * Configuración de Spring Security: inicio de sesión, cuentas en MySQL y permisos por rol.
 *
 * <ul>
 *   <li>ADMIN: todo, incluido /reportes y /usuarios.</li>
 *   <li>ALMACEN: resumen, materiales, movimientos, órdenes de trabajo y alertas.</li>
 *   <li>TALLER: consulta del catálogo de materiales y mermas y retazos.</li>
 * </ul>
 * Toda ruta que no aparece en las reglas se bloquea con denyAll(): una pantalla nueva
 * debe agregarse aquí de forma explícita.
 */
@Configuration
public class SeguridadConfig {

    /**
     * Gestor de cuentas que lee y escribe las tablas users y authorities (definidas en schema.sql).
     */
    @Bean
    JdbcUserDetailsManager usuarios(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    /**
     * Encriptador de contraseñas con BCrypt: en la base nunca se guarda una contraseña en texto plano.
     */
    @Bean
    BCryptPasswordEncoder codificador() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Registro de sesiones abiertas; permite cerrar las sesiones de una cuenta cuando el administrador la modifica.
     */
    @Bean
    SessionRegistry sesiones() {
        return new SessionRegistryImpl();
    }

    /**
     * Avisa al registro de sesiones cuando una sesión se crea o se destruye, para mantenerlo al día.
     */
    @Bean
    HttpSessionEventPublisher eventosSesion() {
        return new HttpSessionEventPublisher();
    }

    /**
     * Reglas de acceso por ruta, formulario de login y cierre de sesión.
     * El orden importa: Spring aplica la primera regla que coincide con la ruta.
     */
    @Bean
    SecurityFilterChain permisos(HttpSecurity http, SessionRegistry sesiones) throws Exception {
        http.authorizeHttpRequests(reglas -> reglas
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/usuarios", "/usuarios/**", "/reportes").hasRole("ADMIN")
                .requestMatchers("/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/css/almacen.css").permitAll()
                .requestMatchers(HttpMethod.GET, "/inicio", "/materiales", "/materiales/").authenticated()
                .requestMatchers("/mermas", "/mermas/**").hasAnyRole("ADMIN", "TALLER")
                .requestMatchers("/", "/materiales/**", "/movimientos", "/movimientos/**", "/alertas", "/alertas/**",
                        "/ordenes", "/ordenes/**")
                    .hasAnyRole("ADMIN", "ALMACEN")
                .anyRequest().denyAll())
            .sessionManagement(s -> s.maximumSessions(-1).sessionRegistry(sesiones).expiredUrl("/login"))
            .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/inicio", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?salida").permitAll());
        return http.build();
    }
}
