package com.proyectomobiliario.melaminastock.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Agrega a todas las vistas tres indicadores de rol (administra, gestionaAlmacen, gestionaTaller).
 * Las plantillas los usan con th:if para mostrar solo los enlaces y botones permitidos;
 * la protección real de cada ruta está en SeguridadConfig.
 */
@ControllerAdvice
public class PermisosVista {

    /**
     * Calcula los indicadores de rol del usuario de la petición y los deja en el modelo.
     *
     * @param request petición actual, de donde se lee el rol del usuario
     * @param model   modelo de la vista que se va a mostrar
     */
    @ModelAttribute
    public void permisos(HttpServletRequest request, Model model) {
        boolean admin = request.isUserInRole("ADMIN");
        model.addAttribute("administra", admin);
        model.addAttribute("gestionaAlmacen", admin || request.isUserInRole("ALMACEN"));
        model.addAttribute("gestionaTaller", admin || request.isUserInRole("TALLER"));
    }
}
