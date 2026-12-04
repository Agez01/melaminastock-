package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import com.proyectomobiliario.melaminastock.service.MaterialService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador web para la gestión de materiales (inventario).
 */
@Controller
@RequestMapping("/materiales")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    /**
     * Muestra el catálogo de materiales con opción de búsqueda por nombre o código.
     */
    @GetMapping
    public String listar(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("materiales", materialService.listar(q));
        model.addAttribute("q", q);
        if (!model.containsAttribute("nuevoMaterial")) {
            model.addAttribute("nuevoMaterial", new Material());
        }
        model.addAttribute("tipos", TipoMaterial.values());
        model.addAttribute("hayErrores", false);
        model.addAttribute("modoEdicion", false);
        return "materiales/lista";
    }

    /**
     * Procesa el guardado y la actualización de un material con validaciones.
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("nuevoMaterial") Material material,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirectAttributes) {

        boolean esNuevo = material.getId() == null;

        if (!result.hasErrors()) {
            materialService.buscarPorCodigo(material.getCodigo()).ifPresent(existente -> {
                if (esNuevo || !existente.getId().equals(material.getId())) {
                    result.rejectValue("codigo", "codigo.duplicado",
                            "Ya existe un material registrado con ese código.");
                }
            });
        }

        if (result.hasErrors()) {
            model.addAttribute("materiales", materialService.listar());
            model.addAttribute("tipos", TipoMaterial.values());
            model.addAttribute("hayErrores", true);
            model.addAttribute("modoEdicion", !esNuevo);
            return "materiales/lista";
        }

        if (esNuevo) {
            materialService.guardar(material);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Material registrado exitosamente en MySQL.");
        } else {
            Material actualizado = materialService.actualizarDatos(material);
            if (actualizado == null) {
                redirectAttributes.addFlashAttribute("mensajeError",
                        "El material que intenta actualizar ya no existe.");
                return "redirect:/materiales";
            }
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Material actualizado exitosamente. El stock solo cambia desde Movimientos.");
        }

        return "redirect:/materiales";
    }

    /**
     * Procesa la eliminación de un material vía formulario/modal POST.
     */
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        if (id == null || materialService.listarId(id).isEmpty()) {
            redirectAttributes.addFlashAttribute("mensajeError",
                    "El material que intenta eliminar ya no existe.");
            return "redirect:/materiales";
        }

        materialService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensajeExito",
                "Material retirado del catálogo.");
        return "redirect:/materiales";
    }
}
