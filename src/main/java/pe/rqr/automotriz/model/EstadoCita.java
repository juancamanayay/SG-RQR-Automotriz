package pe.rqr.automotriz.model;

import jakarta.persistence.*;

/** Catálogo de estados de una cita... alimenta la lista desplegable del CRUD de Citas. */
@Entity
@Table(name = "estado_cita")
public class EstadoCita {

    @Id
    @Column(length = 20)
    private String codigo;

    @Column(nullable = false, length = 60)
    private String descripcion;

    @Column(nullable = false)
    private Integer orden = 0;

    public EstadoCita() { }

    public EstadoCita(String codigo, String descripcion, Integer orden) {
        this.codigo = codigo; this.descripcion = descripcion; this.orden = orden;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Integer getOrden() { return orden; }
    public void setOrden(Integer orden) { this.orden = orden; }
}
