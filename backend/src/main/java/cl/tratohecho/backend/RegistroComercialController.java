package cl.tratohecho.backend;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RegistroComercialController {
    private final RegistroComercialRepository registros;
    private final ObjectMapper objectMapper;

    public RegistroComercialController(RegistroComercialRepository registros, ObjectMapper objectMapper) {
        this.registros = registros;
        this.objectMapper = objectMapper;
    }

    @GetMapping({"/cotizaciones", "/ordenes-compra", "/facturas"})
    public List<RegistroComercial> listar(org.springframework.web.context.request.ServletWebRequest request) {
        return registros.findAllByTipoRecursoOrderById(tipoDesdeRuta(request));
    }

    @GetMapping({"/cotizaciones/{id}", "/ordenes-compra/{id}", "/facturas/{id}"})
    public RegistroComercial obtener(@PathVariable String id,
                                     org.springframework.web.context.request.ServletWebRequest request) {
        return buscar(id, tipoDesdeRuta(request));
    }

    @PostMapping({"/cotizaciones", "/ordenes-compra", "/facturas"})
    public ResponseEntity<RegistroComercial> crear(@RequestBody JsonNode payload,
                                                    org.springframework.web.context.request.ServletWebRequest request) {
        String id = idDesdePayload(payload);
        String tipo = tipoDesdeRuta(request);
        if (registros.findByIdAndTipoRecurso(id, tipo).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El registro ya existe");
        }
        RegistroComercial registro = new RegistroComercial(id, tipo, serializar(payload));
        return ResponseEntity.status(HttpStatus.CREATED).body(registros.save(registro));
    }

    @PutMapping({"/cotizaciones/{id}", "/ordenes-compra/{id}", "/facturas/{id}"})
    public RegistroComercial actualizar(@PathVariable String id, @RequestBody JsonNode payload,
                                        org.springframework.web.context.request.ServletWebRequest request) {
        if (!id.equals(idDesdePayload(payload))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del recurso no coincide");
        }
        RegistroComercial registro = buscar(id, tipoDesdeRuta(request));
        registro.actualizar(serializar(payload));
        return registros.save(registro);
    }

    @DeleteMapping({"/cotizaciones/{id}", "/ordenes-compra/{id}", "/facturas/{id}"})
    public ResponseEntity<Void> eliminar(@PathVariable String id,
                                         org.springframework.web.context.request.ServletWebRequest request) {
        RegistroComercial registro = buscar(id, tipoDesdeRuta(request));
        registros.delete(registro);
        return ResponseEntity.noContent().build();
    }

    private RegistroComercial buscar(String id, String tipo) {
        return registros.findByIdAndTipoRecurso(id, tipo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String tipoDesdeRuta(org.springframework.web.context.request.ServletWebRequest request) {
        String uri = request.getRequest().getRequestURI();
        if (uri.contains("/cotizaciones")) return "cotizaciones";
        if (uri.contains("/ordenes-compra")) return "ordenes-compra";
        return "facturas";
    }

    private String idDesdePayload(JsonNode payload) {
        JsonNode id = payload.get("id");
        if (id == null || !id.isTextual() || id.asText().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo id es obligatorio");
        }
        return id.asText();
    }

    private String serializar(JsonNode payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "JSON inválido", exception);
        }
    }
}