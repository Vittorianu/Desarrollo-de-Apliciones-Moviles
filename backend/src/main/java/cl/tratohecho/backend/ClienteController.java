package cl.tratohecho.backend;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/api/v1/clientes")
public class ClienteController {
    private final ClienteRepository clientes;

    public ClienteController(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    @GetMapping
    public List<Cliente> listar() {
        return clientes.findAll();
    }

    @GetMapping("/{id}")
    public Cliente obtener(@PathVariable String id) {
        return clientes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<Cliente> crear(@Valid @RequestBody ClienteRequest solicitud) {
        Cliente creado = new Cliente(
                solicitud.id(), solicitud.razonSocial(), solicitud.rut(), solicitud.direccion(), true
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(clientes.save(creado));
    }

    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable String id, @Valid @RequestBody ClienteRequest solicitud) {
        Cliente cliente = obtener(id);
        cliente.actualizarDesde(new Cliente(
                id, solicitud.razonSocial(), solicitud.rut(), solicitud.direccion(), solicitud.activo()
        ));
        return clientes.save(cliente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable String id) {
        Cliente cliente = obtener(id);
        cliente.desactivar();
        clientes.save(cliente);
        return ResponseEntity.noContent().build();
    }

    public record ClienteRequest(
            @NotBlank String id,
            @NotBlank String razonSocial,
            @NotBlank String rut,
            String direccion,
            boolean activo
    ) {
    }
}