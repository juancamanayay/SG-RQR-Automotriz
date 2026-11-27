package pe.rqr.automotriz.controller;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.rqr.automotriz.model.*;
import pe.rqr.automotriz.repository.CitaRepository;
import pe.rqr.automotriz.repository.ComprobanteRepository;
import pe.rqr.automotriz.repository.ServicioRepository;
import pe.rqr.automotriz.repository.UsuarioRepository;
import pe.rqr.automotriz.repository.VehiculoRepository;
import pe.rqr.automotriz.security.UsuarioSesion;
import pe.rqr.automotriz.service.ComprobanteService;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/portal")
public class PortalController {

    private static final String SIN_FICHA = "Tu cuenta no tiene una ficha de cliente asociada. Comunícate con el administrador.";

    private final UsuarioRepository usuarios;
    private final CitaRepository citas;
    private final VehiculoRepository vehiculos;
    private final ServicioRepository servicios;

    private final ComprobanteRepository comprobantes;
    private final ComprobanteService comprobanteServicio;

    public PortalController(UsuarioRepository usuarios, CitaRepository citas,
                            VehiculoRepository vehiculos, ServicioRepository servicios,
                            ComprobanteRepository comprobantes, ComprobanteService comprobanteServicio) {
        this.usuarios = usuarios;
        this.citas = citas;
        this.vehiculos = vehiculos;
        this.servicios = servicios;
        this.comprobantes = comprobantes;
        this.comprobanteServicio = comprobanteServicio;
    }

    /** Ficha de cliente ligada al usuario de la sesión (vacía si no tiene). */
    private Optional<Cliente> clienteDe(UsuarioSesion sesion) {
        return usuarios.findById(sesion.getIdUsuario()).map(Usuario::getCliente);
    }

    @GetMapping
    public String inicio(@SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion, Model model) {
        Optional<Usuario> u = usuarios.findById(sesion.getIdUsuario());
        if (u.isEmpty()) {
            return "redirect:/login";
        }
        Cliente c = u.get().getCliente();
        List<Cita> misCitas = c == null ? List.of()
                : citas.findByCliente_IdClienteOrderByFechaDescHoraDesc(c.getIdCliente());
        model.addAttribute("datos", u.get());
        model.addAttribute("misVehiculos", c == null ? List.of() : c.getVehiculos());
        model.addAttribute("misCitas", misCitas);
        model.addAttribute("sinFicha", c == null);
        return "portal/inicio";
    }

    // -----PEDIR CITA ---

    @GetMapping("/agendar")
    public String agendar(@RequestParam(required = false) Integer servicio,
                          @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion, Model model) {
        AgendarForm form = new AgendarForm();
        form.setIdServicio(servicio);
        model.addAttribute("pedido", form);
        cargarCombos(sesion, model);
        return "portal/agendar";
    }

    @PostMapping("/agendar")
    public String guardarCita(@Valid @ModelAttribute("pedido") AgendarForm form, BindingResult resultado,
                              @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                              Model model, RedirectAttributes ra) {
        Optional<Cliente> cliente = clienteDe(sesion);
        if (cliente.isEmpty()) {
            ra.addFlashAttribute("error", SIN_FICHA);
            return "redirect:/portal";
        }
        LocalDate hoy = LocalDate.now();
        if (!resultado.hasFieldErrors("fecha") && form.getFecha().isBefore(hoy)) {
            resultado.rejectValue("fecha", "fecha.pasada", "La fecha no puede ser anterior a hoy");
        }
        if (!resultado.hasFieldErrors("fecha") && !resultado.hasFieldErrors("hora")
                && form.getFecha().equals(hoy) && form.getHora().isBefore(LocalTime.now())) {
            resultado.rejectValue("hora", "hora.pasada", "Esa hora ya pasó; elige una hora posterior");
        }
        // el vehículo debe ser del propio cliente (no se confía en el id que llega del formulario)
        Optional<Vehiculo> vehiculo = form.getIdVehiculo() == null ? Optional.empty()
                : vehiculos.findById(form.getIdVehiculo())
                        .filter(v -> v.getCliente().getIdCliente().equals(cliente.get().getIdCliente()));
        if (!resultado.hasFieldErrors("idVehiculo") && vehiculo.isEmpty()) {
            resultado.rejectValue("idVehiculo", "vehiculo.ajeno", "Selecciona uno de tus vehículos");
        }
        Optional<Servicio> servicio = form.getIdServicio() == null ? Optional.empty()
                : servicios.findById(form.getIdServicio());
        if (!resultado.hasFieldErrors("idServicio") && servicio.isEmpty()) {
            resultado.rejectValue("idServicio", "servicio.invalido", "El servicio seleccionado no existe");
        }
        if (resultado.hasErrors()) {
            cargarCombos(sesion, model);
            return "portal/agendar";
        }

        Cita cita = new Cita();
        cita.setCliente(cliente.get());
        cita.setVehiculo(vehiculo.get());
        cita.setServicio(servicio.get());
        cita.setFecha(form.getFecha());
        cita.setHora(form.getHora());
        cita.setEstado("PENDIENTE");
        citas.save(cita);
        ra.addFlashAttribute("mensaje", "Tu cita fue registrada y quedó PENDIENTE de confirmación.");
        return "redirect:/portal";
    }

    @PostMapping("/citas/{id}/cancelar")
    public String cancelar(@PathVariable Integer id,
                           @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion, RedirectAttributes ra) {
        Optional<Cliente> cliente = clienteDe(sesion);
        Optional<Cita> cita = citas.findById(id);
        if (cliente.isEmpty() || cita.isEmpty()
                || !cita.get().getCliente().getIdCliente().equals(cliente.get().getIdCliente())) {
            ra.addFlashAttribute("error", "La cita no existe.");
        } else if (!"PENDIENTE".equals(cita.get().getEstado()) && !"CONFIRMADA".equals(cita.get().getEstado())) {
            ra.addFlashAttribute("error", "Solo se pueden cancelar citas pendientes o confirmadas.");
        } else {
            cita.get().setEstado("CANCELADA");
            citas.save(cita.get());
            ra.addFlashAttribute("mensaje", "Tu cita fue cancelada.");
        }
        return "redirect:/portal";
    }

    // ------- MIS VEHÍCULOS ---

    @PostMapping("/vehiculos")
    public String agregarVehiculo(@RequestParam String placa, @RequestParam(required = false) String marca,
                                  @RequestParam(required = false) String modelo,
                                  @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                                  RedirectAttributes ra) {
        Optional<Cliente> cliente = clienteDe(sesion);
        if (cliente.isEmpty()) {
            ra.addFlashAttribute("error", SIN_FICHA);
            return "redirect:/portal";
        }
        String p = placa == null ? "" : placa.trim().toUpperCase();
        if (!p.matches("^[A-Z0-9-]{5,10}$")) {
            ra.addFlashAttribute("error", "La placa debe tener de 5 a 10 caracteres (letras, números o guion).");
            return "redirect:/portal";
        }
        Vehiculo v = new Vehiculo();
        v.setCliente(cliente.get());
        v.setPlaca(p);
        v.setMarca(marca == null || marca.isBlank() ? null : marca.trim());
        v.setModelo(modelo == null || modelo.isBlank() ? null : modelo.trim());
        try {
            vehiculos.save(v);
            ra.addFlashAttribute("mensaje", "Vehículo agregado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "Ya existe un vehículo registrado con esa placa.");
        }
        return "redirect:/portal";
    }

    @PostMapping("/vehiculos/{id}/eliminar")
    public String eliminarVehiculo(@PathVariable Integer id,
                                   @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                                   RedirectAttributes ra) {
        Optional<Cliente> cliente = clienteDe(sesion);
        Optional<Vehiculo> v = vehiculos.findById(id);
        if (cliente.isEmpty() || v.isEmpty()
                || !v.get().getCliente().getIdCliente().equals(cliente.get().getIdCliente())) {
            ra.addFlashAttribute("error", "El vehículo no existe.");
        } else if (citas.existsByVehiculo_IdVehiculo(id)) {
            ra.addFlashAttribute("error", "Ese vehículo tiene citas registradas; no se puede eliminar.");
        } else {
            vehiculos.delete(v.get());
            ra.addFlashAttribute("mensaje", "Vehículo eliminado correctamente.");
        }
        return "redirect:/portal";
    }

    // ------------------------------ MI COMPROBANTE ------------------------------

    /** Comprobante de una cita propia; si la cita es de otra persona, no existe para este cliente. */
    private Optional<Comprobante> comprobanteDeMiCita(Integer idCita, UsuarioSesion sesion) {
        Optional<Cliente> cliente = clienteDe(sesion);
        if (cliente.isEmpty()) {
            return Optional.empty();
        }
        return comprobantes.findByCita_IdCita(idCita)
                .filter(c -> c.getCita().getCliente().getIdCliente().equals(cliente.get().getIdCliente()));
    }

    @GetMapping("/citas/{id}/comprobante")
    public String verComprobante(@PathVariable Integer id,
                                 @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                                 Model model, RedirectAttributes ra) {
        Optional<Comprobante> c = comprobanteDeMiCita(id, sesion);
        if (c.isEmpty()) {
            ra.addFlashAttribute("error", "El comprobante no existe.");
            return "redirect:/portal";
        }
        model.addAttribute("comprobante", c.get());
        model.addAttribute("empresa", comprobanteServicio.empresa());
        model.addAttribute("enLetras", comprobanteServicio.enLetras(c.get()));
        model.addAttribute("pdfUrl", "/portal/citas/" + id + "/comprobante/pdf");
        model.addAttribute("volverUrl", "/portal");
        model.addAttribute("volverTexto", "Volver a mi portal");
        model.addAttribute("activo", "portal");
        return "citas/comprobante";
    }

    @GetMapping("/citas/{id}/comprobante/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Integer id,
                                               @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion) {
        Optional<Comprobante> c = comprobanteDeMiCita(id, sesion);
        if (c.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return CobroController.pdf(comprobanteServicio.generarPdf(c.get()), c.get().getNumeroCompleto());
    }

    private void cargarCombos(UsuarioSesion sesion, Model model) {
        List<Vehiculo> mios = clienteDe(sesion).map(Cliente::getVehiculos).orElse(List.of());
        model.addAttribute("misVehiculos", mios);
        model.addAttribute("listaServicios", servicios.findAll(Sort.by("nombre")));
        model.addAttribute("hoy", LocalDate.now().toString());
    }
}
