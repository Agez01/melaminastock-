package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.service.MaterialService;
import com.proyectomobiliario.melaminastock.service.OrdenNoDisponibleException;
import com.proyectomobiliario.melaminastock.service.RetazoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controlador para la administración de mermas y retazos de tableros de melamina.
 */
@Controller
@RequestMapping("/mermas")
public class MermaController {

    private final RetazoService retazoService;
    private final MaterialService materialService;

    public MermaController(RetazoService retazoService, MaterialService materialService) {
        this.retazoService = retazoService;
        this.materialService = materialService;
    }

    /**
     * Muestra la lista de retazos y el formulario de registro de mermas de tableros.
     */
    @GetMapping
    public String listar(Model model) {
        // Filtrar exclusivamente materiales que sean tableros o planchas de melamina
        List<Material> tableros = materialService.listarTodos().stream()
                .filter(m -> "plancha".equalsIgnoreCase(m.getUnidadMedida())
                        || (m.getNombre() != null && m.getNombre().toLowerCase().contains("tablero")))
                .toList();

        model.addAttribute("retazos", retazoService.listarTodos());
        model.addAttribute("tableros", tableros);
        // Solo las órdenes en proceso pueden generar retazos
        model.addAttribute("ordenes", materialService.listarOrdenesEnProceso());
        return "mermas/lista";
    }

    /**
     * Guarda un nuevo retazo generado en la fabricación.
     */
    @PostMapping("/guardar")
    public String guardar(@RequestParam("materialId") Integer materialId,
                          @RequestParam("ordenTrabajoId") Integer ordenTrabajoId,
                          @RequestParam("largo") Double largo,
                          @RequestParam("ancho") Double ancho,
                          @RequestParam(value = "reutilizable", defaultValue = "false") boolean reutilizable,
                          RedirectAttributes redirectAttributes) {

        if (largo == null || ancho == null || largo < 0.05 || largo > 3.00
                || ancho < 0.05 || ancho > 3.00) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    "Las medidas del retazo deben estar entre 0,05 y 3,00 metros.");
            return "redirect:/mermas";
        }

        boolean guardado;
        try {
            guardado = retazoService.guardar(materialId, ordenTrabajoId, largo, ancho, reutilizable);
        } catch (OrdenNoDisponibleException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/mermas";
        }
        if (guardado) {
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Retazo registrado satisfactoriamente.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeError",
                    "No se pudo registrar el retazo. Verifique que el tablero y la orden existan.");
        }
        return "redirect:/mermas";
    }

    /**
     * Elimina un retazo del almacén.
     */
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        if (retazoService.eliminar(id)) {
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Retazo eliminado correctamente.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeError",
                    "El retazo que intenta eliminar ya no existe.");
        }
        return "redirect:/mermas";
    }
}
