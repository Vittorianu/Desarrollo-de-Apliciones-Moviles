package cl.tratohecho.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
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
}