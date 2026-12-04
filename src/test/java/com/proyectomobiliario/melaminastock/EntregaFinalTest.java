package com.proyectomobiliario.melaminastock;

import com.proyectomobiliario.melaminastock.interfaces.IMaterial;
import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.Movimiento;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import com.proyectomobiliario.melaminastock.service.MaterialService;
import com.proyectomobiliario.melaminastock.service.MovimientoService;
import com.proyectomobiliario.melaminastock.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("demo")
@AutoConfigureMockMvc
class EntregaFinalTest {
    @Autowired MockMvc mvc;
    @Autowired MaterialService materiales;
    @Autowired IMaterial catalogo;
    @Autowired MovimientoService movimientos;
    @Autowired UsuarioService usuarios;

    private MockHttpSession ingresar(String usuario, String clave) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin().user(usuario).password(clave))
            .andExpect(authenticated().withUsername(usuario)).andReturn().getRequest().getSession(false);
    }

    @Test
    void conservaHistorialDelMaterialRetiradoYFiltraTotales() throws Exception {
        var sesion = ingresar("admin", "DemoAdmin-2026");
        var m = materiales.guardar(new Material(null, "QA-HIST", "Material de prueba histórica",
            TipoMaterial.MATERIA_PRIMA, "par", 1, 0));
        assertThat(movimientos.registrarEntrada(m.getId(), 3)).isTrue();
        materiales.eliminar(m.getId());
        assertThat(materiales.listar()).extracting(Material::getId).doesNotContain(m.getId());
        assertThat(catalogo.findById(m.getId())).isPresent();
        assertThat(movimientos.registrarEntrada(m.getId(), 1)).isFalse();
        mvc.perform(get("/reportes").session(sesion).param("materialId", m.getId().toString()).param("tipo", "ENTRADA"))
            .andExpect(status().isOk()).andExpect(model().attribute("filas", hasSize(1)))
            .andExpect(model().attribute("entradas", hasEntry("par", 3L)));
        mvc.perform(get("/reportes").session(sesion).param("materialId", m.getId().toString()).param("hasta", "2000-01-01"))
            .andExpect(model().attribute("filas", empty()));
        mvc.perform(get("/reportes").session(sesion).param("desde","2026-12-01").param("hasta","2026-11-01"))
            .andExpect(model().attributeExists("errorFiltro"));
    }

    @Test
    void administraCuentasYProtegeSuPropioAcceso() throws Exception {
        var sesion = ingresar("admin", "DemoAdmin-2026");
        usuarios.guardar("admin", "qa.usuario", "TALLER", "ClavePrueba123", true, true);
        usuarios.guardar("admin", "qa.usuario", "ALMACEN", "", false, false);
        assertThat(usuarios.listar()).contains(new UsuarioService.Cuenta("qa.usuario", "ALMACEN", false));
        assertThatThrownBy(() -> usuarios.guardar("admin","admin","TALLER","",true,false))
            .isInstanceOf(IllegalArgumentException.class);
        mvc.perform(get("/usuarios").session(sesion)).andExpect(status().isOk()).andExpect(content().string(containsString("qa.usuario")));
    }

    @Test
    void laEntradaRegistraComoResponsableAlUsuarioQueInicioSesion() throws Exception {
        var sesion = ingresar("almacen", "DemoAlmacen-2026");
        var m = materiales.guardar(new Material(null, "QA-RESP", "Material para probar el responsable",
            TipoMaterial.MATERIA_PRIMA, "unidad", 0, 0));

        mvc.perform(post("/movimientos/entrada").session(sesion).with(csrf())
                .param("materialId", m.getId().toString()).param("cantidad", "4")
                .param("observacion", "Guía 001-2345"))
            .andExpect(redirectedUrl("/movimientos"));

        Movimiento registrado = movimientos.listarTodos().stream()
            .filter(v -> v.getMaterial().getId().equals(m.getId())).findFirst().orElseThrow();
        assertThat(registrado.getUsuario()).isEqualTo("almacen");
        assertThat(registrado.getObservacion()).isEqualTo("Guía 001-2345");
        mvc.perform(get("/movimientos").session(sesion))
            .andExpect(content().string(containsString("Guía 001-2345")));
    }

    @Test
    void reservaUsuariosYReportesAlAdministrador() throws Exception {
        var sesion = ingresar("almacen", "DemoAlmacen-2026");
        mvc.perform(get("/usuarios").session(sesion)).andExpect(status().isForbidden());
        mvc.perform(get("/reportes").session(sesion)).andExpect(status().isForbidden());
    }
}
