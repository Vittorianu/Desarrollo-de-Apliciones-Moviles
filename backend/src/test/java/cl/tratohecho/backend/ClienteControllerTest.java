package cl.tratohecho.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.TestPropertySource;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:tratohecho-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ClienteControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void listaClientesDePrueba() throws Exception {
        mvc.perform(get("/api/v1/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").exists());
    }

        @Test
        void listaCatalogosParaLosSelectoresDeLaApp() throws Exception {
                mvc.perform(get("/api/v1/catalogos"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.monedas", hasSize(3)))
                                .andExpect(jsonPath("$.monedas[0].codigo").value("CLP"))
                                .andExpect(jsonPath("$.estadosCotizacion", hasSize(5)))
                                .andExpect(jsonPath("$.estadosCotizacion[2].codigo").value("ACEPTADA"));
        }

    @Test
    void listaDatosComercialesDemoParaPostman() throws Exception {
        mvc.perform(get("/api/v1/cotizaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].tipoRecurso").value("cotizaciones"));
        mvc.perform(get("/api/v1/ordenes-compra"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("OC-DEMO-1"));
        mvc.perform(get("/api/v1/facturas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("FAC-DEMO-1"));
    }

    @Test
    void ejecutaCrudDeCliente() throws Exception {
        String cliente = """
                {"id":"CLI-TEST-1","razonSocial":"Cliente de prueba","rut":"11.111.111-1","direccion":"Santiago","activo":true}
                """;

        mvc.perform(post("/api/v1/clientes").contentType(MediaType.APPLICATION_JSON).content(cliente))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("CLI-TEST-1"));

        mvc.perform(get("/api/v1/clientes/CLI-TEST-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.razonSocial").value("Cliente de prueba"));

        String actualizado = """
                {"id":"CLI-TEST-1","razonSocial":"Cliente actualizado","rut":"11.111.111-1","direccion":"Valparaíso","activo":true}
                """;
        mvc.perform(put("/api/v1/clientes/CLI-TEST-1").contentType(MediaType.APPLICATION_JSON).content(actualizado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.direccion").value("Valparaíso"));

        mvc.perform(delete("/api/v1/clientes/CLI-TEST-1")).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/clientes/CLI-TEST-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }

    @Test
    void ejecutaCrudDeCotizacionesOrdenesYFacturas() throws Exception {
        verificarCrud("cotizaciones", "COT-TEST-1", "folio", "COT-TEST-1", "COT-TEST-1-EDIT");
        verificarCrud("ordenes-compra", "OC-TEST-1", "numeroOrden", "OC-900", "OC-901");
        verificarCrud("facturas", "FAC-TEST-1", "folioFactura", "F-900", "F-901");
    }

    private void verificarCrud(String recurso, String id, String propiedad, String inicial, String actualizado)
            throws Exception {
        String uri = "/api/v1/" + recurso;
        String body = "{\"id\":\"" + id + "\",\"" + propiedad + "\":\"" + inicial + "\"}";
        String update = "{\"id\":\"" + id + "\",\"" + propiedad + "\":\"" + actualizado + "\"}";

        mvc.perform(post(uri).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.tipoRecurso").value(recurso));
        mvc.perform(get(uri + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenidoJson").value(org.hamcrest.Matchers.containsString(inicial)));
        mvc.perform(put(uri + "/" + id).contentType(MediaType.APPLICATION_JSON).content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenidoJson").value(org.hamcrest.Matchers.containsString(actualizado)));
        mvc.perform(delete(uri + "/" + id)).andExpect(status().isNoContent());
        mvc.perform(get(uri + "/" + id)).andExpect(status().isNotFound());
    }
}