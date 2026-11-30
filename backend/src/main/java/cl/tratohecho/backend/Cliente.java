package cl.tratohecho.backend;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class Cliente {
    @Id
    private String id;

    @Column(nullable = false)
    private String razonSocial;

    @Column(nullable = false, unique = true)
    private String rut;

    private String direccion;
    private boolean activo = true;

    protected Cliente() {
    }

    public Cliente(String id, String razonSocial, String rut, String direccion, boolean activo) {
        this.id = id;
        this.razonSocial = razonSocial;
        this.rut = rut;
        this.direccion = direccion;
        this.activo = activo;
    }

    public String getId() {
        return id;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getRut() {
        return rut;
    }

    public String getDireccion() {
        return direccion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void actualizarDesde(Cliente cambios) {
        razonSocial = cambios.razonSocial;
        rut = cambios.rut;
        direccion = cambios.direccion;
        activo = cambios.activo;
    }

    public void desactivar() {
        activo = false;
    }
}