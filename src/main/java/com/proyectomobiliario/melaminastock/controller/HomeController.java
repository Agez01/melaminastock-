package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.service.MaterialService;
import com.proyectomobiliario.melaminastock.service.MovimientoService;
import com.proyectomobiliario.melaminastock.service.RetazoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador principal para el Dashboard de la carpintería.
 */
@Controller
public class HomeController {

    private final MaterialService materialService;
    private final MovimientoService movimientoService;
    private final RetazoService retazoService;

    public HomeController(MaterialService materialService, MovimientoService movimientoService, RetazoService retazoService) {
        this.materialService = materialService;
        this.movimientoService = movimientoService;
        this.retazoService = retazoService;
    }

    /**
     * Muestra el Dashboard principal con los 4 indicadores clave y lista corta de alertas.
     */
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("totalMateriales", materialService.listarTodos().size());
        var alertas = materialService.listarBajoMinimo();
        var movimientos = movimientoService.listarTodos();
        model.addAttribute("totalBajoMinimo", alertas.size());
        model.addAttribute("totalMovimientos", movimientos.size());
        model.addAttribute("recientes", movimientos.stream().limit(3).toList());
        model.addAttribute("totalRetazos", retazoService.contarDisponibles());
        model.addAttribute("alertas", alertas);
        return "index";
    }
}
