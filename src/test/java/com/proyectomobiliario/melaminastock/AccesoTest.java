package com.proyectomobiliario.melaminastock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class AccesoTest {
    @Autowired MockMvc mvc;

    private MockHttpSession ingresar(String usuario, String clave) throws Exception {
        return (MockHttpSession) mvc.perform(formLogin().user(usuario).password(clave))
            .andExpect(authenticated().withUsername(usuario)).andReturn().getRequest().getSession(false);
    }

    @Test
    void exigeSesionYRechazaClaveIncorrecta() throws Exception {
        mvc.perform(get("/materiales")).andExpect(redirectedUrl("/login"));
        mvc.perform(formLogin().user("admin").password("incorrecta")).andExpect(unauthenticated());
    }

    @Test
    void tallerConsultaCatalogoPeroNoPuedeModificarlo() throws Exception {
        var sesion = ingresar("taller", "DemoTaller-2026");
        mvc.perform(get("/inicio").session(sesion)).andExpect(redirectedUrl("/mermas"));
        mvc.perform(get("/materiales").session(sesion)).andExpect(status().isOk());
        mvc.perform(post("/materiales/eliminar").session(sesion).with(csrf()).param("id", "1"))
            .andExpect(status().isForbidden());
        mvc.perform(get("/movimientos").session(sesion)).andExpect(status().isForbidden());
    }

    @Test
    void almacenYAdministradorTienenPermisosDistintos() throws Exception {
        var almacen = ingresar("almacen", "DemoAlmacen-2026");
        mvc.perform(get("/movimientos").session(almacen)).andExpect(status().isOk());
        mvc.perform(get("/mermas").session(almacen)).andExpect(status().isForbidden());
        var admin = ingresar("admin", "DemoAdmin-2026");
        mvc.perform(get("/mermas").session(admin)).andExpect(status().isOk());
        mvc.perform(post("/materiales/eliminar").session(admin)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(admin).with(csrf())).andExpect(unauthenticated());
    }
}
