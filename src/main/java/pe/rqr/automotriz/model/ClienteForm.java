package pe.rqr.automotriz.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos del formulario de cliente; la ciudad llega como id ...lista desplegable cargada desde la BD... */
public class ClienteForm {

    private Integer idCliente;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede pasar de 100 caracteres")
    private String nombre;

    @Pattern(regexp = "^$|^[0-9+ ]{6,20}$", message = "El teléfono solo puede tener números (mínimo 6)")
    private String telefono;

    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 120)
    private String email;

    @NotNull(message = "Selecciona una ciudad")
    private Integer idCiudad;

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Integer getIdCiudad() { return idCiudad; }
    public void setIdCiudad(Integer idCiudad) { this.idCiudad = idCiudad; }
}
