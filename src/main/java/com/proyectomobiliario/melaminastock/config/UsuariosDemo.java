package com.proyectomobiliario.melaminastock.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea las cuentas de demostración (admin, almacen y taller) al arrancar con el perfil "demo".
 * Sin este perfil no se crea ninguna cuenta, para que un despliegue real no tenga claves conocidas.
 * Las contraseñas se guardan encriptadas con BCrypt en la tabla users de Spring Security.
 */
@Component
@Profile("demo")
public class UsuariosDemo implements CommandLineRunner {
    private final JdbcUserDetailsManager usuarios;
    private final PasswordEncoder codificador;

    public UsuariosDemo(JdbcUserDetailsManager usuarios, PasswordEncoder codificador) {
        this.usuarios = usuarios;
        this.codificador = codificador;
    }

    /**
     * Se ejecuta una vez al iniciar la aplicación y crea las tres cuentas si todavía no existen.
     *
     * @param args argumentos de arranque (no se usan)
     */
    @Override
    @Transactional
    public void run(String... args) {
        crear("admin", "DemoAdmin-2026", "ADMIN");
        crear("almacen", "DemoAlmacen-2026", "ALMACEN");
        crear("taller", "DemoTaller-2026", "TALLER");
    }

    // Solo crea la cuenta si no existe, para no reiniciar una contraseña cambiada por el administrador
    private void crear(String nombre, String clave, String rol) {
        if (!usuarios.userExists(nombre)) {
            usuarios.createUser(User.withUsername(nombre)
                .password(codificador.encode(clave)).roles(rol).build());
        }
    }
}
