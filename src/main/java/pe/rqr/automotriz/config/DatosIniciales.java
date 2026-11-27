package pe.rqr.automotriz.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.rqr.automotriz.model.Ciudad;
import pe.rqr.automotriz.model.EstadoCita;
import pe.rqr.automotriz.model.Servicio;
import pe.rqr.automotriz.model.Usuario;
import pe.rqr.automotriz.repository.CiudadRepository;
import pe.rqr.automotriz.repository.EstadoCitaRepository;
import pe.rqr.automotriz.repository.ServicioRepository;
import pe.rqr.automotriz.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.util.List;

/** Carga los catálogos y el administrador inicial la primera vez (solo si las tablas están vacías). */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final ServicioRepository servicios;
    private final CiudadRepository ciudades;
    private final EstadoCitaRepository estadosCita;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public DatosIniciales(ServicioRepository servicios, CiudadRepository ciudades,
                          EstadoCitaRepository estadosCita, UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.servicios = servicios;
        this.ciudades = ciudades;
        this.estadosCita = estadosCita;
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (servicios.count() == 0) {
            servicios.saveAll(List.of(
                    new Servicio("Pulido de lunas", "Pulido y recuperación de lunas", new BigDecimal("120.00"), 90),
                    new Servicio("Reparación de quiñes", "Reparación localizada de daños en lunas", new BigDecimal("80.00"), 60),
                    new Servicio("Desabollado PDR", "Desabollado sin pintura", new BigDecimal("180.00"), 120)));
        }
        if (ciudades.count() == 0) {
            ciudades.saveAll(List.of(
                    new Ciudad("Lima"), new Ciudad("Arequipa"), new Ciudad("Trujillo"), new Ciudad("Chiclayo"),
                    new Ciudad("Piura"), new Ciudad("Cusco"), new Ciudad("Huancayo"), new Ciudad("Iquitos")));
        }
        if (estadosCita.count() == 0) {
            estadosCita.saveAll(List.of(
                    new EstadoCita("PENDIENTE", "Pendiente", 1),
                    new EstadoCita("CONFIRMADA", "Confirmada", 2),
                    new EstadoCita("ATENDIDA", "Atendida", 3),
                    new EstadoCita("CANCELADA", "Cancelada", 4)));
        }
        // el estado ENTREGADA lo asigna el cobro; se agrega también a bases creadas antes del trabajo final
        if (!estadosCita.existsById("ENTREGADA")) {
            estadosCita.save(new EstadoCita("ENTREGADA", "Entregada (cobrada)", 5));
        }
        if (usuarios.count() == 0) {
            // administrador usuario "admin" / clave admin123
            Usuario admin = new Usuario();
            admin.setDni("00000001");
            admin.setNombres("Administrador");
            admin.setApellidos("RQR");
            admin.setUsuario("admin");
            admin.setClave(encoder.encode("admin123"));
            admin.setPerfil(Usuario.ADMINISTRADOR);
            admin.setEstado(Usuario.ACTIVO);
            usuarios.save(admin);
        }
    }
}
