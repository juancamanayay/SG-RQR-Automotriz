package pe.rqr.automotriz.controller;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.rqr.automotriz.repository.CitaRepository;
import pe.rqr.automotriz.repository.ClienteRepository;
import pe.rqr.automotriz.repository.ServicioRepository;


@Controller
public class PublicController {

    private final ServicioRepository servicios;
    private final ClienteRepository clientes;
    private final CitaRepository citas;

    public PublicController(ServicioRepository servicios, ClienteRepository clientes, CitaRepository citas) {
        this.servicios = servicios;
        this.clientes = clientes;
        this.citas = citas;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("servicios", servicios.findAll(Sort.by("idServicio")));
        model.addAttribute("totalClientes", clientes.count());
        model.addAttribute("totalCitas", citas.count());
        return "publico/inicio";
    }

    @GetMapping("/nosotros")
    public String nosotros() {
        return "publico/nosotros";
    }

    /** Catálogo de servicios cargado desde la tabla servicio.... */
    @GetMapping("/servicios")
    public String servicios(Model model) {
        model.addAttribute("servicios", servicios.findAll(Sort.by("idServicio")));
        return "publico/servicios";
    }

    @GetMapping("/galeria")
    public String galeria() {
        return "publico/galeria";
    }
}
