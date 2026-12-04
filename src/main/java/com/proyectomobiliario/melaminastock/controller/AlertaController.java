package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.service.MaterialService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Controlador para la visualización de alertas de inventario crítico.
 */
@Controller
@RequestMapping("/alertas")
public class AlertaController {

    private final MaterialService materialService;

    public AlertaController(MaterialService materialService) {
        this.materialService = materialService;
    }

    /**
     * Muestra la tabla de materiales que se encuentran en o por debajo del stock mínimo.
     */
    @GetMapping
    public String listarAlertas(Model model) {
        List<Material> materialesBajoMinimo = materialService.listarBajoMinimo();
        model.addAttribute("materialesBajoMinimo", materialesBajoMinimo);
        return "alertas/lista";
    }
}
