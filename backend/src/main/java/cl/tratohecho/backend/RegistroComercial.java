package cl.tratohecho.backend;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "registros_comerciales")
public class RegistroComercial {
    @Id
    private String id;

    @Column(name = "tipo_recurso", nullable = false)
    private String tipoRecurso;

    @Column(name = "contenido_json", nullable = false, columnDefinition = "CLOB")
    private String contenidoJson;

    protected RegistroComercial() {
    }

    public RegistroComercial(String id, String tipoRecurso, String contenidoJson) {
        this.id = id;
        this.tipoRecurso = tipoRecurso;
        this.contenidoJson = contenidoJson;
    }

    public String getId() {
        return id;
    }

    public String getTipoRecurso() {
        return tipoRecurso;
    }

    public String getContenidoJson() {
        return contenidoJson;
    }

    public void actualizar(String contenidoJson) {
        this.contenidoJson = contenidoJson;
    }
}