package pe.rqr.automotriz.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.rqr.automotriz.model.CobroForm;
import pe.rqr.automotriz.model.Cita;
import pe.rqr.automotriz.model.Comprobante;
import pe.rqr.automotriz.model.Usuario;
import pe.rqr.automotriz.repository.CitaRepository;
import pe.rqr.automotriz.repository.ComprobanteRepository;
import pe.rqr.automotriz.repository.UsuarioRepository;
import pe.rqr.automotriz.security.UsuarioSesion;
import pe.rqr.automotriz.service.ComprobanteService;

import java.util.Optional;

/** Cobro de citas, comprobantes (vista y PDF) y módulo de ventas. Solo el administrador (lo filtra el interceptor). */
@Controller
public class CobroController {

    private final CitaRepository citas;
    private final ComprobanteRepository comprobantes;
    private final UsuarioRepository usuarios;
    private final ComprobanteService servicio;

    public CobroController(CitaRepository citas, ComprobanteRepository comprobantes,
                           UsuarioRepository usuarios, ComprobanteService servicio) {
        this.citas = citas;
        this.comprobantes = comprobantes;
        this.usuarios = usuarios;
        this.servicio = servicio;
    }

    @GetMapping("/citas/{id}/cobrar")
    public String cobrar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Optional<Cita> cita = citas.findById(id);
        String motivo = cita.isEmpty() ? "La cita no existe." : servicio.motivoNoCobrable(cita.get());
        if (motivo != null) {
            ra.addFlashAttribute("error", motivo);
            return "redirect:/citas";
        }
        CobroForm form = new CobroForm();
        // se sugiere el nombre y el DNI de la cuenta del cliente, si la tiene
        Optional<Usuario> cuenta = usuarios.findFirstByCliente_IdCliente(cita.get().getCliente().getIdCliente());
        form.setNombreCliente(cuenta.isPresent() ? cuenta.get().getNombreCompleto() : cita.get().getCliente().getNombre());
        cuenta.ifPresent(u -> form.setDocCliente(u.getDni()));
        model.addAttribute("cobro", form);
        cargarVista(model, cita.get());
        return "citas/cobrar";
    }

    @PostMapping("/citas/{id}/cobrar")
    public String registrarCobro(@PathVariable Integer id, @Valid @ModelAttribute("cobro") CobroForm form,
                                 BindingResult resultado,
                                 @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion sesion,
                                 Model model, RedirectAttributes ra) {
        Optional<Cita> cita = citas.findById(id);
        String motivo = cita.isEmpty() ? "La cita no existe." : servicio.motivoNoCobrable(cita.get());
        if (motivo != null) {
            ra.addFlashAttribute("error", motivo);
            return "redirect:/citas";
        }
        servicio.validar(form, cita.get(), resultado);
        if (resultado.hasErrors()) {
            cargarVista(model, cita.get());
            return "citas/cobrar";
        }
        Comprobante c = servicio.emitir(cita.get(), form, sesion.getUsuario());
        ra.addFlashAttribute("mensaje", "Cobro registrado. Comprobante " + c.getNumeroCompleto()
                + " emitido; la cita pasó a ENTREGADA.");
        return "redirect:/citas/" + id + "/comprobante";
    }

    @GetMapping("/citas/{id}/comprobante")
    public String verComprobante(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Optional<Comprobante> c = comprobantes.findByCita_IdCita(id);
        if (c.isEmpty()) {
            ra.addFlashAttribute("error", "Esa cita no tiene comprobante.");
            return "redirect:/citas";
        }
        model.addAttribute("comprobante", c.get());
        model.addAttribute("empresa", servicio.empresa());
        model.addAttribute("enLetras", servicio.enLetras(c.get()));
        model.addAttribute("pdfUrl", "/citas/" + id + "/comprobante/pdf");
        model.addAttribute("volverUrl", "/citas");
        model.addAttribute("volverTexto", "Volver a citas");
        model.addAttribute("activo", "citas");
        return "citas/comprobante";
    }

    @GetMapping("/citas/{id}/comprobante/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Integer id) {
        Optional<Comprobante> c = comprobantes.findByCita_IdCita(id);
        if (c.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return pdf(servicio.generarPdf(c.get()), c.get().getNumeroCompleto());
    }

    /** Respuesta PDF; también la usa el portal del cliente. */
    static ResponseEntity<byte[]> pdf(byte[] bytes, String numero) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_PDF);
        h.setContentDisposition(ContentDisposition.inline().filename(numero + ".pdf").build());
        return ResponseEntity.ok().headers(h).body(bytes);
    }

    @GetMapping("/admin/comprobantes")
    public String ventas(Model model) {
        model.addAttribute("ventas", comprobantes.findAllByOrderByIdComprobanteDesc());
        model.addAttribute("totalVendido", comprobantes.totalVendido());
        return "admin/comprobantes";
    }

    private void cargarVista(Model model, Cita cita) {
        model.addAttribute("cita", cita);
        model.addAttribute("montos", servicio.calcularMontos(cita.getServicio().getPrecio()));
        model.addAttribute("metodos", Comprobante.METODOS);
    }
}
