package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.service.UsuarioService;
import java.security.Principal;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador de la pantalla de usuarios (solo ADMIN). Recibe el formulario, delega las reglas
 * en UsuarioService y redirige con un mensaje de éxito o de error.
 */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioService servicio;
    public UsuarioController(UsuarioService servicio) { this.servicio = servicio; }

    /**
     * Muestra la lista de cuentas.
     */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("cuentas", servicio.listar());
        return "usuarios";
    }

    /**
     * Crea o edita una cuenta. El administrador que hace el cambio se toma de la sesión (Principal).
     */
    @PostMapping("/guardar")
    public String guardar(Principal actor, @RequestParam String nombre, @RequestParam String rol,
                          @RequestParam(defaultValue = "") String clave, @RequestParam(defaultValue = "false") boolean activa,
                          @RequestParam(defaultValue = "false") boolean nueva, RedirectAttributes mensajes) {
        try {
            servicio.guardar(actor.getName(), nombre.trim(), rol, clave, activa, nueva);
            mensajes.addFlashAttribute("exito", nueva ? "Cuenta creada." : "Cuenta actualizada.");
        } catch (IllegalArgumentException e) {
            mensajes.addFlashAttribute("errorUsuario", e.getMessage());
        } catch (DuplicateKeyException e) {
            mensajes.addFlashAttribute("errorUsuario", "El usuario ya existe.");
        }
        return "redirect:/usuarios";
    }
}
