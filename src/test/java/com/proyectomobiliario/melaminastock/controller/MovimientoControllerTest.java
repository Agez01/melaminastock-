package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import com.proyectomobiliario.melaminastock.service.MaterialService;
import com.proyectomobiliario.melaminastock.service.MovimientoService;
import com.proyectomobiliario.melaminastock.service.OrdenNoDisponibleException;
import com.proyectomobiliario.melaminastock.service.StockInsuficienteException;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.security.Principal;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WithMockUser(roles = "ADMIN")
@WebMvcTest(MovimientoController.class)
class MovimientoControllerTest {

    /** Usuario de la sesión: en @WebMvcTest el Principal se entrega explícitamente en cada petición. */
    private static final Principal SESION = () -> "almacen";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimientoService movimientoService;

    @MockitoBean
    private MaterialService materialService;

    @Test
    void registraUnaEntradaValida() throws Exception {
        when(movimientoService.registrarEntrada(1, 5, "almacen", null)).thenReturn(true);

        mockMvc.perform(post("/movimientos/entrada").with(csrf()).principal(SESION)
                        .param("materialId", "1")
                        .param("cantidad", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/movimientos"))
                .andExpect(flash().attributeExists("mensajeExito"));
    }

    @Test
    void laEntradaGuardaComoResponsableAlUsuarioDeLaSesionYSuObservacion() throws Exception {
        when(movimientoService.registrarEntrada(1, 5, "almacen", "Guía 001-2345")).thenReturn(true);

        var resultado = mockMvc.perform(post("/movimientos/entrada").with(csrf()).principal(SESION)
                        .param("materialId", "1")
                        .param("cantidad", "5")
                        .param("observacion", "Guía 001-2345"));
        verify(movimientoService).registrarEntrada(1, 5, "almacen", "Guía 001-2345");
        resultado.andExpect(flash().attributeExists("mensajeExito"));
    }

    @Test
    void laSalidaGuardaComoResponsableAlUsuarioDeLaSesion() throws Exception {
        Material material = new Material(1, "TAB-01", "Tablero", TipoMaterial.MATERIA_PRIMA, "plancha", 9, 2);
        when(movimientoService.registrarSalida(1, 1, 1, "almacen", "Módulo alto")).thenReturn(material);

        mockMvc.perform(post("/movimientos/salida").with(csrf()).principal(SESION)
                        .param("materialId", "1")
                        .param("cantidad", "1")
                        .param("ordenTrabajoId", "1")
                        .param("observacion", "Módulo alto"))
                .andExpect(flash().attributeExists("mensajeExito"));
        verify(movimientoService).registrarSalida(1, 1, 1, "almacen", "Módulo alto");
    }

    @Test
    void informaCuandoLaEntradaNoSePuedeRegistrar() throws Exception {
        when(movimientoService.registrarEntrada(1, 0, "almacen", null)).thenReturn(false);

        mockMvc.perform(post("/movimientos/entrada").with(csrf()).principal(SESION)
                        .param("materialId", "1")
                        .param("cantidad", "0"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/movimientos"))
                .andExpect(flash().attributeExists("mensajeError"));
    }

    @Test
    void informaElErrorCuandoElStockEsInsuficiente() throws Exception {
        when(movimientoService.registrarSalida(1, 99, 1, "almacen", null))
                .thenThrow(new StockInsuficienteException("Stock insuficiente para el material."));

        mockMvc.perform(post("/movimientos/salida").with(csrf()).principal(SESION)
                        .param("materialId", "1")
                        .param("cantidad", "99")
                        .param("ordenTrabajoId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/movimientos"))
                .andExpect(flash().attribute("mensajeError", "Stock insuficiente para el material."));
    }

    @Test
    void informaElErrorCuandoLaOrdenNoEstaEnProceso() throws Exception {
        when(movimientoService.registrarSalida(1, 2, 3, "almacen", null))
                .thenThrow(new OrdenNoDisponibleException("La orden OT-2026-003 está terminada."));

        mockMvc.perform(post("/movimientos/salida").with(csrf()).principal(SESION)
                        .param("materialId", "1")
                        .param("cantidad", "2")
                        .param("ordenTrabajoId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/movimientos"))
                .andExpect(flash().attribute("mensajeError", "La orden OT-2026-003 está terminada."));
    }

    @Test
    void advierteCuandoLaSalidaDejaElStockBajoElMinimo() throws Exception {
        Material material = new Material(1, "TAB-01", "Tablero", TipoMaterial.MATERIA_PRIMA,
                "plancha", 1, 2);
        when(movimientoService.registrarSalida(1, 1, 1, "almacen", null)).thenReturn(material);

        mockMvc.perform(post("/movimientos/salida").with(csrf()).principal(SESION)
                        .param("materialId", "1")
                        .param("cantidad", "1")
                        .param("ordenTrabajoId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/movimientos"))
                .andExpect(flash().attributeExists("mensajeExito", "mensajeAdvertencia"));
    }
}
