package pe.rqr.automotriz.controller;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.rqr.automotriz.model.Servicio;
import pe.rqr.automotriz.model.ServicioForm;
import pe.rqr.automotriz.repository.CitaRepository;
import pe.rqr.automotriz.repository.ServicioRepository;

import java.util.Optional;


@Controller
@RequestMapping("/admin/servicios")
public class ServicioController {

    private final ServicioRepository servicios;
    private final CitaRepository citas;

    public ServicioController(ServicioRepository servicios, CitaRepository citas) {
        this.servicios = servicios;
        this.citas = citas;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("servicios", servicios.findAll(Sort.by("idServicio")));
        return "admin/servicios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("servicio", new ServicioForm());
        return "admin/servicios/form";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("servicio") ServicioForm form, BindingResult resultado,
                          RedirectAttributes ra) {
        if (resultado.hasErrors()) {
            return "admin/servicios/form";
        }
        boolean esNuevo = form.getIdServicio() == null;
        Servicio destino = esNuevo ? new Servicio() : servicios.findById(form.getIdServicio()).orElse(new Servicio());
        destino.setNombre(form.getNombre().trim());
        destino.setDescripcion(form.getDescripcion());
        destino.setPrecio(form.getPrecio());
        destino.setDuracionMin(form.getDuracionMin());
        servicios.save(destino);
        ra.addFlashAttribute("mensaje", esNuevo ? "Servicio registrado correctamente." : "Servicio actualizado correctamente.");
        return "redirect:/admin/servicios";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Optional<Servicio> s = servicios.findById(id);
        if (s.isEmpty()) {
            ra.addFlashAttribute("error", "El servicio no existe.");
            return "redirect:/admin/servicios";
        }
        ServicioForm form = new ServicioForm();
        form.setIdServicio(s.get().getIdServicio());
        form.setNombre(s.get().getNombre());
        form.setDescripcion(s.get().getDescripcion());
        form.setPrecio(s.get().getPrecio());
        form.setDuracionMin(s.get().getDuracionMin());
        model.addAttribute("servicio", form);
        return "admin/servicios/form";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id, RedirectAttributes ra) {
        if (citas.existsByServicio_IdServicio(id)) {
            ra.addFlashAttribute("error", "El servicio tiene citas registradas; no se puede eliminar.");
            return "redirect:/admin/servicios";
        }
        try {
            servicios.deleteById(id);
            ra.addFlashAttribute("mensaje", "Servicio eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo eliminar el servicio porque tiene datos relacionados.");
        }
        return "redirect:/admin/servicios";
    }
}
