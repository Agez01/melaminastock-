package com.proyectomobiliario.melaminastock.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador de acceso: muestra el formulario de inicio de sesión y, después de ingresar,
 * envía a cada rol a su pantalla inicial. El POST de /login lo procesa Spring Security.
 */
@Controller
public class AccesoController {

    /**
     * Muestra el formulario de inicio de sesión.
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Pantalla de entrada después del login: el operario de taller va a Mermas y retazos
     * (su única sección de trabajo) y los demás roles al resumen del almacén.
     */
    @GetMapping("/inicio")
    public String inicio(HttpServletRequest request) {
        return request.isUserInRole("TALLER") ? "redirect:/mermas" : "redirect:/";
    }
}
