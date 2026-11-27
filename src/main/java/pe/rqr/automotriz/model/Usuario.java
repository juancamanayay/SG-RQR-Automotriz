package pe.rqr.automotriz.model;

import jakarta.persistence.*;

/** Cuenta de acceso al sistema (login). Un usuario con perfil CLIENTE queda ligado a un registro de cliente. */
@Entity
@Table(name = "usuario")
public class Usuario {

    public static final String CLIENTE = "CLIENTE";
    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String ACTIVO = "ACTIVO";
    public static final String INACTIVO = "INACTIVO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(nullable = false, unique = true, length = 8)
    private String dni;

    @Column(nullable = false, length = 80)
    private String nombres;

    @Column(nullable = false, length = 80)
    private String apellidos;

    @Column(nullable = false, unique = true, length = 30)
    private String usuario;

    /** Clave cifrada con BCrypt (nunca en texto plano). */
    @Column(nullable = false, length = 100)
    private String clave;

    @Column(nullable = false, length = 20)
    private String perfil = CLIENTE;

    @Column(nullable = false, length = 10)
    private String estado = ACTIVO;

    @ManyToOne
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    public String getNombreCompleto() {
        return ((nombres == null ? "" : nombres) + " " + (apellidos == null ? "" : apellidos)).trim();
    }

    public boolean isActivo() { return ACTIVO.equals(estado); }
    public boolean isAdministrador() { return ADMINISTRADOR.equals(perfil); }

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
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
