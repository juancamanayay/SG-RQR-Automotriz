package pe.rqr.automotriz.model;

import jakarta.persistence.*;

/** Catálogo de ciudades....alimenta la lista desplegable del CRUD de Clientes. */
@Entity
@Table(name = "ciudad")
public class Ciudad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ciudad")
    private Integer idCiudad;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    public Ciudad() { }

    public Ciudad(String nombre) { this.nombre = nombre; }

    public Integer getIdCiudad() { return idCiudad; }
    public void setIdCiudad(Integer idCiudad) { this.idCiudad = idCiudad; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
