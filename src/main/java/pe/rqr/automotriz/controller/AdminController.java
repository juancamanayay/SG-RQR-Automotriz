package pe.rqr.automotriz.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.rqr.automotriz.repository.CitaRepository;
import pe.rqr.automotriz.repository.ClienteRepository;
import pe.rqr.automotriz.repository.ComprobanteRepository;
import pe.rqr.automotriz.repository.ServicioRepository;
import pe.rqr.automotriz.repository.UsuarioRepository;

/** Ambiente del administrador: panel con accesos a los módulos. */
@Controller
public class AdminController {

    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;
    private final CitaRepository citas;
    private final ServicioRepository servicios;
    private final ComprobanteRepository comprobantes;

    public AdminController(UsuarioRepository usuarios, ClienteRepository clientes, CitaRepository citas,
                           ServicioRepository servicios, ComprobanteRepository comprobantes) {
        this.usuarios = usuarios;
        this.clientes = clientes;
        this.citas = citas;
        this.servicios = servicios;
        this.comprobantes = comprobantes;
    }

    @GetMapping("/admin")
    public String inicio(Model model) {
        model.addAttribute("totalUsuarios", usuarios.count());
        model.addAttribute("totalClientes", clientes.count());
        model.addAttribute("totalCitas", citas.count());
        model.addAttribute("totalServicios", servicios.count());
        model.addAttribute("totalVentas", comprobantes.count());
        model.addAttribute("totalVendido", comprobantes.totalVendido());
        return "admin/inicio";
    }
}
