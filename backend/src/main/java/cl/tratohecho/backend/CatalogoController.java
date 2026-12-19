package cl.tratohecho.backend;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalogos")
public class CatalogoController {
    @GetMapping
    public Catalogos listar() {
        return new Catalogos(
                List.of(
                        new Moneda("CLP", "$", 0),
                        new Moneda("USD", "US$", 2),
                        new Moneda("UF", "UF", 4)
                ),
                List.of(
                        new Opcion("BORRADOR", "Borrador"),
                        new Opcion("ENVIADA", "Enviada"),
                        new Opcion("ACEPTADA", "Aceptada"),
                        new Opcion("RECHAZADA", "Rechazada"),
                        new Opcion("FACTURADA", "Facturada")
                )
        );
    }

    public record Catalogos(List<Moneda> monedas, List<Opcion> estadosCotizacion) {
    }

    public record Moneda(String codigo, String simbolo, int decimales) {
    }

    public record Opcion(String codigo, String etiqueta) {
    }
}