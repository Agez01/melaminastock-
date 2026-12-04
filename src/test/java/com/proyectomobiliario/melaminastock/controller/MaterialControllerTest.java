package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import com.proyectomobiliario.melaminastock.service.MaterialService;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WithMockUser(roles = "ADMIN")
@WebMvcTest(MaterialController.class)
class MaterialControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MaterialService materialService;

    @Test
    void listaMaterialesConLosDatosDelServicio() throws Exception {
        when(materialService.listar(null)).thenReturn(List.of(material(1, "TAB-01", 10, 2)));

        mockMvc.perform(get("/materiales"))
                .andExpect(status().isOk())
                .andExpect(view().name("materiales/lista"))
                .andExpect(model().attributeExists("materiales", "nuevoMaterial", "tipos"))
                .andExpect(model().attribute("modoEdicion", false));
    }

    @Test
    void registraUnMaterialNuevo() throws Exception {
        when(materialService.buscarPorCodigo("TAB-01")).thenReturn(Optional.empty());
        when(materialService.guardar(any(Material.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/materiales/guardar").with(csrf())
                        .param("codigo", "TAB-01")
                        .param("nombre", "Tablero de prueba")
                        .param("tipo", "MATERIA_PRIMA")
                        .param("unidadMedida", "plancha")
                        .param("stockActual", "10")
                        .param("stockMinimo", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/materiales"))
                .andExpect(flash().attribute("mensajeExito", containsString("registrado")));

        verify(materialService).guardar(any(Material.class));
    }

    @Test
    void rechazaUnCodigoDuplicadoSinLanzarError500() throws Exception {
        when(materialService.buscarPorCodigo("TAB-01"))
                .thenReturn(Optional.of(material(99, "TAB-01", 1, 1)));
        when(materialService.listar()).thenReturn(List.of());

        mockMvc.perform(post("/materiales/guardar").with(csrf())
                        .param("codigo", "TAB-01")
                        .param("nombre", "Material duplicado")
                        .param("tipo", "MATERIA_PRIMA")
                        .param("unidadMedida", "plancha")
                        .param("stockActual", "1")
                        .param("stockMinimo", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("materiales/lista"))
                .andExpect(model().attributeHasFieldErrors("nuevoMaterial", "codigo"))
                .andExpect(model().attribute("hayErrores", true));
    }

    @Test
    void rechazaCamposInvalidosYConservaElFormulario() throws Exception {
        when(materialService.listar()).thenReturn(List.of());

        mockMvc.perform(post("/materiales/guardar").with(csrf())
                        .param("codigo", "AB")
                        .param("nombre", "")
                        .param("tipo", "")
                        .param("unidadMedida", "plancha")
                        .param("stockActual", "-5")
                        .param("stockMinimo", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("materiales/lista"))
                .andExpect(model().attributeHasFieldErrors("nuevoMaterial",
                        "codigo", "nombre", "tipo", "stockActual"));
    }

    @Test
    void actualizaUnMaterialSinCambiarElStock() throws Exception {
        Material existente = material(5, "TAB-05", 8, 2);
        when(materialService.buscarPorCodigo("TAB-05")).thenReturn(Optional.of(existente));
        when(materialService.actualizarDatos(any(Material.class))).thenReturn(existente);

        mockMvc.perform(post("/materiales/guardar").with(csrf())
                        .param("id", "5")
                        .param("codigo", "TAB-05")
                        .param("nombre", "Tablero actualizado")
                        .param("tipo", "MATERIA_PRIMA")
                        .param("unidadMedida", "plancha")
                        .param("stockActual", "999")
                        .param("stockMinimo", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/materiales"))
                .andExpect(flash().attributeExists("mensajeExito"));

        verify(materialService).actualizarDatos(any(Material.class));
    }

    @Test
    void eliminaUnMaterialExistente() throws Exception {
        when(materialService.listarId(5)).thenReturn(Optional.of(material(5, "TAB-05", 8, 2)));

        mockMvc.perform(post("/materiales/eliminar").with(csrf()).param("id", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/materiales"))
                .andExpect(flash().attributeExists("mensajeExito"));

        verify(materialService).eliminar(5);
    }

    @Test
    void noEliminaUnMaterialInexistente() throws Exception {
        when(materialService.listarId(99)).thenReturn(Optional.empty());

        mockMvc.perform(post("/materiales/eliminar").with(csrf()).param("id", "99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/materiales"))
                .andExpect(flash().attributeExists("mensajeError"));

        verify(materialService, org.mockito.Mockito.never()).eliminar(99);
    }

    private Material material(int id, String codigo, int stock, int minimo) {
        return new Material(id, codigo, "Material " + codigo, TipoMaterial.MATERIA_PRIMA,
                "plancha", stock, minimo);
    }
}
