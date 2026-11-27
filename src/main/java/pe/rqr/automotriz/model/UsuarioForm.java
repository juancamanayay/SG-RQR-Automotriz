package pe.rqr.automotriz.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos del formulario de registro (público) y del CRUD de usuarios (administrador). */
public class UsuarioForm {

    private Integer idUsuario;

    @NotNull(message = "El DNI es obligatorio")
    @Pattern(regexp = "^[0-9]{8}$", message = "El DNI debe tener exactamente 8 números")
    private String dni;

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 80, message = "Los nombres no pueden pasar de 80 caracteres")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 80, message = "Los apellidos no pueden pasar de 80 caracteres")
    private String apellidos;

    @NotNull(message = "El usuario es obligatorio")
    @Pattern(regexp = "^[A-Za-z0-9._]{4,30}$",
            message = "El usuario debe tener de 4 a 30 caracteres (letras, números, punto o guion bajo)")
    private String usuario;

    /** se copian a la ficha de cliente cuando el perfil es CLIENTE */
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 120, message = "El correo no puede pasar de 120 caracteres")
    private String email;

    @Pattern(regexp = "^$|^[0-9+ ]{6,20}$", message = "El teléfono solo puede tener números (mínimo 6)")
    private String telefono;

    /** Se valida en UsuarioService: obligatoria al crear, opcional al editar. */
    private String clave;

    private String confirmarClave;

    @NotBlank(message = "Selecciona el perfil")
    private String perfil = Usuario.CLIENTE;

    private String estado = Usuario.ACTIVO;

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getConfirmarClave() { return confirmarClave; }
    public void setConfirmarClave(String confirmarClave) { this.confirmarClave = confirmarClave; }
    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
