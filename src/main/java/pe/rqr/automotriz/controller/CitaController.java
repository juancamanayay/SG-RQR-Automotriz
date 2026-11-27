package pe.rqr.automotriz.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.rqr.automotriz.model.Cita;
import pe.rqr.automotriz.model.CitaForm;
import pe.rqr.automotriz.model.Vehiculo;
import pe.rqr.automotriz.repository.CitaRepository;
import pe.rqr.automotriz.model.Comprobante;
import pe.rqr.automotriz.repository.ClienteRepository;
import pe.rqr.automotriz.repository.ComprobanteRepository;
import pe.rqr.automotriz.repository.EstadoCitaRepository;
import pe.rqr.automotriz.repository.ServicioRepository;
import pe.rqr.automotriz.repository.VehiculoRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/* citas ...relaciona cliente, vehículo y servicio */
@Controller
@RequestMapping("/citas")
public class CitaController {

    private static final String ENTREGADA = "ENTREGADA";
    private static final String YA_COBRADA = "La cita ya fue cobrada: no se puede editar ni eliminar.";

    private final CitaRepository citas;
    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;
    private final ServicioRepository servicios;
    private final EstadoCitaRepository estadosCita;
    private final ComprobanteRepository comprobantes;

    public CitaController(CitaRepository citas, ClienteRepository clientes,
                          VehiculoRepository vehiculos, ServicioRepository servicios,
                          EstadoCitaRepository estadosCita, ComprobanteRepository comprobantes) {
        this.citas = citas;
        this.clientes = clientes;
        this.vehiculos = vehiculos;
        this.servicios = servicios;
        this.estadosCita = estadosCita;
        this.comprobantes = comprobantes;
    }

    /* lista todas las citas.... */
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("citas", citas.findAll(Sort.by("idCita")));
        Map<Integer, Comprobante> porCita = new HashMap<>();
        comprobantes.findAll().forEach(c -> porCita.put(c.getCita().getIdCita(), c));
        model.addAttribute("comprobantes", porCita);
        return "citas/lista";
    }

    /**  formulario vacío.... */
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        CitaForm form = new CitaForm();
        form.setFecha(LocalDate.now());
        model.addAttribute("cita", form);
        cargarCombos(model);
        return "citas/form";
    }

    /**  guarda la cita...si trae id, actualiza. */
    @PostMapping
    public String guardar(@Valid @ModelAttribute("cita") CitaForm form, BindingResult resultado,
                          Model model, RedirectAttributes ra) {
        if (!resultado.hasErrors()) {
            Optional<Vehiculo> v = vehiculos.findById(form.getIdVehiculo());
            if (v.isEmpty() || !v.get().getCliente().getIdCliente().equals(form.getIdCliente())) {
                resultado.rejectValue("idVehiculo", "vehiculo.invalido",
                        "El vehículo no pertenece al cliente seleccionado");
            }
        }
        if (!resultado.hasFieldErrors("estado") && !estadosCita.existsById(form.getEstado())) {
            resultado.rejectValue("estado", "estado.invalido", "El estado seleccionado no existe");
        }
        if (!resultado.hasFieldErrors("estado") && ENTREGADA.equals(form.getEstado())) {
            resultado.rejectValue("estado", "estado.entregada", "El estado ENTREGADA lo asigna el cobro de la cita");
        }
        if (resultado.hasErrors()) {
            cargarCombos(model);
            return "citas/form";
        }
        boolean esNueva = form.getIdCita() == null;
        Cita cita = esNueva ? new Cita() : citas.findById(form.getIdCita()).orElse(new Cita());
        if (!esNueva && ENTREGADA.equals(cita.getEstado())) {
            ra.addFlashAttribute("error", YA_COBRADA);
            return "redirect:/citas";
        }
        cita.setCliente(clientes.getReferenceById(form.getIdCliente()));
        cita.setVehiculo(vehiculos.getReferenceById(form.getIdVehiculo()));
        cita.setServicio(servicios.getReferenceById(form.getIdServicio()));
        cita.setFecha(form.getFecha());
        cita.setHora(form.getHora());
        cita.setEstado(form.getEstado());
        citas.save(cita);
        ra.addFlashAttribute("mensaje", esNueva ? "Cita registrada correctamente." : "Cita actualizada correctamente.");
        return "redirect:/citas";
    }

    /** carga la cita .... */
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Optional<Cita> c = citas.findById(id);
        if (c.isEmpty()) {
            ra.addFlashAttribute("error", "La cita no existe.");
            return "redirect:/citas";
        }
        if (ENTREGADA.equals(c.get().getEstado())) {
            ra.addFlashAttribute("error", YA_COBRADA);
            return "redirect:/citas";
        }
        CitaForm form = new CitaForm();
        form.setIdCita(c.get().getIdCita());
        form.setIdCliente(c.get().getCliente().getIdCliente());
        form.setIdVehiculo(c.get().getVehiculo().getIdVehiculo());
        form.setIdServicio(c.get().getServicio().getIdServicio());
        form.setFecha(c.get().getFecha());
        form.setHora(c.get().getHora());
        form.setEstado(c.get().getEstado());
        model.addAttribute("cita", form);
        cargarCombos(model);
        return "citas/form";
    }

    /** elimina la cita.... */
    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        Optional<Cita> c = citas.findById(id);
        if (c.isPresent() && (ENTREGADA.equals(c.get().getEstado()) || comprobantes.existsByCita_IdCita(id))) {
            ra.addFlashAttribute("error", YA_COBRADA);
            return "redirect:/citas";
        }
        citas.deleteById(id);
        ra.addFlashAttribute("mensaje", "Cita eliminada correctamente.");
        return "redirect:/citas";
    }

    private void cargarCombos(Model model) {
        model.addAttribute("listaClientes", clientes.findAll(Sort.by("idCliente")));
        model.addAttribute("listaVehiculos", vehiculos.findAll(Sort.by("idVehiculo")));
        model.addAttribute("listaServicios", servicios.findAll(Sort.by("idServicio")));
        model.addAttribute("estados", estadosCita.findAll(Sort.by("orden")).stream()
                .filter(e -> !ENTREGADA.equals(e.getCodigo())).toList());
    }
}
