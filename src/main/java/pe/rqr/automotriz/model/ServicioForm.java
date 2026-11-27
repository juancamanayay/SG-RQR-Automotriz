package pe.rqr.automotriz.model;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Datos del formulario de servicios ...catálogo del taller. */
public class ServicioForm {

    private Integer idServicio;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede pasar de 100 caracteres")
    private String nombre;

    @Size(max = 255, message = "La descripción no puede pasar de 255 caracteres")
    private String descripcion;

    @NotNull(message = "Ingresa el precio referencial")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "Usa hasta 2 decimales")
    private BigDecimal precio;

    @NotNull(message = "Ingresa la duración en minutos")
    @Min(value = 1, message = "La duración mínima es 1 minuto")
    @Max(value = 1440, message = "La duración máxima es 1440 minutos")
    private Integer duracionMin;

    public Integer getIdServicio() { return idServicio; }
    public void setIdServicio(Integer idServicio) { this.idServicio = idServicio; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getDuracionMin() { return duracionMin; }
    public void setDuracionMin(Integer duracionMin) { this.duracionMin = duracionMin; }
}
