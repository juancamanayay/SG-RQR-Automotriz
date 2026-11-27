package pe.rqr.automotriz.security;

import pe.rqr.automotriz.model.Usuario;

import java.io.Serializable;

/** Lo que se guarda en la sesión HTTP cuando el login es correcto (sin la clave). */
public class UsuarioSesion implements Serializable {

    public static final String ATRIBUTO = "usuarioSesion";

    private final Integer idUsuario;
    private final String usuario;
    private final String nombreCompleto;
    private final String perfil;

    public UsuarioSesion(Usuario u) {
        this.idUsuario = u.getIdUsuario();
        this.usuario = u.getUsuario();
        this.nombreCompleto = u.getNombreCompleto();
        this.perfil = u.getPerfil();
    }

    public boolean esAdministrador() { return Usuario.ADMINISTRADOR.equals(perfil); }

    /** Página de inicio según el perfil. */
    public String rutaInicio() { return esAdministrador() ? "/admin" : "/portal"; }

    public Integer getIdUsuario() { return idUsuario; }
    public String getUsuario() { return usuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getPerfil() { return perfil; }
}
