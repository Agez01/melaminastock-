package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.service.StockInsuficienteException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Traduce los errores más frecuentes de la capa web en mensajes amigables
 * en lugar de mostrar la página de error genérica de Spring Boot.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Código duplicado, clave foránea inválida u otra restricción de MySQL.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String manejarIntegridad(DataIntegrityViolationException ex,
                                    HttpServletRequest request,
                                    RedirectAttributes redirectAttributes) {
        log.warn("Violación de integridad en {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        redirectAttributes.addFlashAttribute("mensajeError",
                "No se pudo completar la operación: el código ya existe o el registro tiene datos relacionados.");
        return "redirect:" + destino(request);
    }

    /**
     * Parámetros faltantes o con un tipo incorrecto en un formulario.
     */
    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public String manejarParametrosInvalidos(Exception ex,
                                             HttpServletRequest request,
                                             RedirectAttributes redirectAttributes) {
        log.warn("Parámetro inválido en {}: {}", request.getRequestURI(), ex.getMessage());
        redirectAttributes.addFlashAttribute("mensajeError",
                "Los datos enviados no son válidos. Revise el formulario e inténtelo nuevamente.");
        return "redirect:" + destino(request);
    }

    /**
     * Salida de stock que excede las existencias.
     */
    @ExceptionHandler(StockInsuficienteException.class)
    public String manejarStockInsuficiente(StockInsuficienteException ex,
                                           RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        return "redirect:/movimientos";
    }

    private String destino(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.startsWith("/materiales")) return "/materiales";
        if (uri.startsWith("/mermas")) return "/mermas";
        if (uri.startsWith("/movimientos")) return "/movimientos";
        return "/";
    }
}
