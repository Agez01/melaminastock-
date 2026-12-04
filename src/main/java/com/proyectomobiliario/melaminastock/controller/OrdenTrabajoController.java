package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.model.EstadoOrden;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import com.proyectomobiliario.melaminastock.service.OrdenTrabajoService;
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

import java.time.LocalDate;

/**
 * Controlador web para la gestión de órdenes de trabajo (roles ADMIN y ALMACEN).
 * Recibe los formularios de los modales, llama al servicio y redirige con un mensaje.
 */
@Controller
@RequestMapping("/ordenes")
public class OrdenTrabajoController {

    private final OrdenTrabajoService ordenTrabajoService;

    public OrdenTrabajoController(OrdenTrabajoService ordenTrabajoService) {
        this.ordenTrabajoService = ordenTrabajoService;
    }

    /**
     * Muestra la lista de órdenes y prepara el formulario vacío del modal "Nueva orden".
     */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("ordenes", ordenTrabajoService.listar());
        if (!model.containsAttribute("nuevaOrden")) {
            OrdenTrabajo nueva = new OrdenTrabajo();
            nueva.setFechaInicio(LocalDate.now());
            model.addAttribute("nuevaOrden", nueva);
        }
        model.addAttribute("estados", EstadoOrden.values());
        model.addAttribute("hayErrores", false);
        model.addAttribute("modoEdicion", false);
        return "ordenes/lista";
    }

    /**
     * Registra o actualiza una orden. Si hay errores de validación vuelve a mostrar el modal con los mensajes.
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("nuevaOrden") OrdenTrabajo orden,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        boolean esNueva = orden.getId() == null;

        if (!result.hasFieldErrors("codigo")
                && !ordenTrabajoService.codigoDisponible(orden.getCodigo(), orden.getId())) {
            result.rejectValue("codigo", "codigo.duplicado", "Ya existe una orden registrada con ese código.");
        }

        if (result.hasErrors()) {
            model.addAttribute("ordenes", ordenTrabajoService.listar());
            model.addAttribute("estados", EstadoOrden.values());
            model.addAttribute("hayErrores", true);
            model.addAttribute("modoEdicion", !esNueva);
            return "ordenes/lista";
        }

        if (ordenTrabajoService.guardar(orden) == null) {
            redirectAttributes.addFlashAttribute("mensajeError", "La orden que intenta actualizar ya no existe.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeExito",
                    esNueva ? "Orden de trabajo registrada correctamente." : "Orden de trabajo actualizada correctamente.");
        }
        return "redirect:/ordenes";
    }

    /**
     * Cierra una orden (pasa a TERMINADA) desde el modal de confirmación.
     */
    @PostMapping("/cerrar")
    public String cerrar(@RequestParam("id") Integer id, RedirectAttributes redirectAttributes) {
        if (ordenTrabajoService.cerrar(id)) {
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Orden cerrada. Ya no acepta salidas de material ni retazos.");
        } else {
            redirectAttributes.addFlashAttribute("mensajeError", "La orden que intenta cerrar ya no existe.");
        }
        return "redirect:/ordenes";
    }
}
