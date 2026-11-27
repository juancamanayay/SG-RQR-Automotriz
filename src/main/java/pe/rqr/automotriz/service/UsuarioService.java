package pe.rqr.automotriz.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import pe.rqr.automotriz.model.Cliente;
import pe.rqr.automotriz.model.Usuario;
import pe.rqr.automotriz.model.UsuarioForm;
import pe.rqr.automotriz.repository.ClienteRepository;
import pe.rqr.automotriz.repository.UsuarioRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Service
public class UsuarioService {

    
    public static class AutenticacionException extends RuntimeException {
        public AutenticacionException(String mensaje) { super(mensaje); }
    }

    private static final List<String> PERFILES = List.of(Usuario.CLIENTE, Usuario.ADMINISTRADOR);
    private static final List<String> ESTADOS = List.of(Usuario.ACTIVO, Usuario.INACTIVO);

    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, ClienteRepository clientes, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.clientes = clientes;
        this.encoder = encoder;
    }

    
    public Usuario autenticar(String usuario, String clave) {
        String nombre = usuario == null ? "" : usuario.trim();
        Optional<Usuario> u = nombre.isEmpty() ? Optional.empty() : usuarios.findByUsuarioIgnoreCase(nombre);
        if (u.isEmpty() || clave == null || !encoder.matches(clave, u.get().getClave())) {
            throw new AutenticacionException("Usuario o clave incorrectos.");
        }
        if (!u.get().isActivo()) {
            throw new AutenticacionException("Tu usuario está dado de baja. Comunícate con el administrador.");
        }
        return u.get();
    }

    /**
     * Validaciones que no cubren las anotaciones: DNI y usuario repetidos, perfil/estado válidos y clave.
     *
     * @param claveObligatoria     true al registrar o crear; false al editar (vacía = no cambiar la clave)
     * @param pedirConfirmacion    true en el registro público (campo "confirmar clave")
     */
    public void validar(UsuarioForm f, boolean claveObligatoria, boolean pedirConfirmacion, BindingResult r) {
        Integer actual = f.getIdUsuario();

        if (!r.hasFieldErrors("dni")) {
            usuarios.findByDni(f.getDni()).ifPresent(otro -> {
                if (!Objects.equals(otro.getIdUsuario(), actual)) {
                    r.rejectValue("dni", "dni.duplicado", "Ya existe un usuario registrado con ese DNI");
                }
            });
        }
        if (!r.hasFieldErrors("usuario")) {
            usuarios.findByUsuarioIgnoreCase(f.getUsuario()).ifPresent(otro -> {
                if (!Objects.equals(otro.getIdUsuario(), actual)) {
                    r.rejectValue("usuario", "usuario.duplicado", "Ese nombre de usuario ya existe, elige otro");
                }
            });
        }
        if (!r.hasFieldErrors("perfil") && !PERFILES.contains(f.getPerfil())) {
            r.rejectValue("perfil", "perfil.invalido", "Selecciona un perfil válido");
        }
        if (f.getEstado() != null && !f.getEstado().isBlank() && !ESTADOS.contains(f.getEstado())) {
            r.rejectValue("estado", "estado.invalido", "Selecciona un estado válido");
        }

        String clave = f.getClave();
        boolean hayClave = clave != null && !clave.isEmpty();
        if (claveObligatoria || hayClave) {
            if (!hayClave || clave.length() < 6 || clave.length() > 50) {
                r.rejectValue("clave", "clave.invalida", "La clave debe tener entre 6 y 50 caracteres");
            } else if (pedirConfirmacion && !clave.equals(f.getConfirmarClave())) {
                r.rejectValue("confirmarClave", "clave.distinta", "Las claves no coinciden");
            }
        }
    }


    @Transactiona
    public Usuario guardar(UsuarioForm f) {
        Usuario u = f.getIdUsuario() == null
                ? new Usuario()
                : usuarios.findById(f.getIdUsuario()).orElseGet(Usuario::new);

        u.setDni(f.getDni());
        u.setNombres(f.getNombres().trim());
        u.setApellidos(f.getApellidos().trim());
        u.setUsuario(f.getUsuario());
        u.setPerfil(f.getPerfil());
        u.setEstado(f.getEstado() == null || f.getEstado().isBlank() ? Usuario.ACTIVO : f.getEstado());
        if (f.getClave() != null && !f.getClave().isEmpty()) {
            u.setClave(encoder.encode(f.getClave()));
        }

        if (Usuario.CLIENTE.equals(u.getPerfil()) && u.getCliente() == null) {
            Cliente c = new Cliente();
            String nombre = u.getNombreCompleto();
            c.setNombre(nombre.length() > 100 ? nombre.substring(0, 100) : nombre);
            c.setEmail(f.getEmail() == null || f.getEmail().isBlank() ? null : f.getEmail().trim());
            c.setTelefono(f.getTelefono() == null || f.getTelefono().isBlank() ? null : f.getTelefono().trim());
            u.setCliente(clientes.save(c));
        }
        return usuarios.save(u);
    }

    
    @Transactional
    public boolean cambiarEstado(Integer idUsuario, String estado) {
        Optional<Usuario> u = usuarios.findById(idUsuario);
        if (u.isEmpty()) {
            return false;
        }
        u.get().setEstado(estado);
        usuarios.save(u.get());
        return true;
    }

    public UsuarioForm aFormulario(Usuario u) {
        UsuarioForm f = new UsuarioForm();
        f.setIdUsuario(u.getIdUsuario());
        f.setDni(u.getDni());
        f.setNombres(u.getNombres());
        f.setApellidos(u.getApellidos());
        f.setUsuario(u.getUsuario());
        f.setPerfil(u.getPerfil());
        f.setEstado(u.getEstado());
        return f;
    }
}
