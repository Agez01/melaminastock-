package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import com.proyectomobiliario.melaminastock.service.OrdenTrabajoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Pruebas del controlador de órdenes de trabajo con MockMvc y el servicio simulado. */
@WithMockUser(roles = "ALMACEN")
@WebMvcTest(OrdenTrabajoController.class)
class OrdenTrabajoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrdenTrabajoService ordenTrabajoService;

    @Test
    void muestraLaListaDeOrdenes() throws Exception {
        when(ordenTrabajoService.listar()).thenReturn(List.of(new OrdenTrabajo(1, "OT-2026-001", "Cliente")));

        mockMvc.perform(get("/ordenes"))
                .andExpect(status().isOk())
                .andExpect(view().name("ordenes/lista"))
                .andExpect(model().attributeExists("ordenes", "nuevaOrden", "estados"));
    }

    @Test
    void registraUnaOrdenValida() throws Exception {
        when(ordenTrabajoService.codigoDisponible("OT-2026-004", null)).thenReturn(true);
        when(ordenTrabajoService.guardar(any(OrdenTrabajo.class))).thenAnswer(i -> i.getArgument(0));

        mockMvc.perform(post("/ordenes/guardar").with(csrf())
                        .param("codigo", "OT-2026-004")
                        .param("cliente", "Cliente Nuevo")
                        .param("fechaInicio", "2026-12-01")
                        .param("estado", "PENDIENTE"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ordenes"))
                .andExpect(flash().attributeExists("mensajeExito"));
    }

    @Test
    void unCodigoRepetidoVuelveAlFormularioConError() throws Exception {
        when(ordenTrabajoService.codigoDisponible("OT-2026-001", null)).thenReturn(false);

        mockMvc.perform(post("/ordenes/guardar").with(csrf())
                        .param("codigo", "OT-2026-001")
                        .param("cliente", "Otro cliente")
                        .param("fechaInicio", "2026-12-01")
                        .param("estado", "PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(view().name("ordenes/lista"))
                .andExpect(model().attribute("hayErrores", true))
                .andExpect(model().attributeHasFieldErrors("nuevaOrden", "codigo"));
        verify(ordenTrabajoService, never()).guardar(any(OrdenTrabajo.class));
    }

    @Test
    void sinClienteNiFechaNoSeGuarda() throws Exception {
        mockMvc.perform(post("/ordenes/guardar").with(csrf())
                        .param("codigo", "OT-2026-005")
                        .param("estado", "PENDIENTE"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("nuevaOrden", "cliente", "fechaInicio"));
        verify(ordenTrabajoService, never()).guardar(any(OrdenTrabajo.class));
    }

    @Test
    void cierraUnaOrden() throws Exception {
        when(ordenTrabajoService.cerrar(eq(1))).thenReturn(true);

        mockMvc.perform(post("/ordenes/cerrar").with(csrf()).param("id", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/ordenes"))
                .andExpect(flash().attributeExists("mensajeExito"));
    }
}
