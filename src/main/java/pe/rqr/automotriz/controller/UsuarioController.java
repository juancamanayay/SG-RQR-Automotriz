package pe.rqr.automotriz.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.rqr.automotriz.model.Usuario;
import pe.rqr.automotriz.model.UsuarioForm;
import pe.rqr.automotriz.repository.UsuarioRepository;
import pe.rqr.automotriz.security.UsuarioSesion;
import pe.rqr.automotriz.service.UsuarioService;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarios;
    private final UsuarioService servicio;

    public UsuarioController(UsuarioRepository usuarios, UsuarioService servicio) {
        this.usuarios = usuarios;
        this.servicio = servicio;
    }

    @GetMapping
    public String listar(@SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion actual, Model model) {
        model.addAttribute("usuarios", usuarios.findAll(Sort.by("idUsuario")));
        model.addAttribute("actualId", actual.getIdUsuario());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        cargarCombos(model);
        return "usuarios/form";
    }

    @PostMapping
    public String guardar(@Valid @ModelAttribute("usuarioForm") UsuarioForm form, BindingResult resultado,
                          @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion actual,
                          HttpSession sesion, Model model, RedirectAttributes ra) {
        boolean esNuevo = form.getIdUsuario() == null;
        servicio.validar(form, esNuevo, false, resultado);

        // el administrador no puede quitarse a sí mismo el acceso
        boolean esPropio = !esNuevo && form.getIdUsuario().equals(actual.getIdUsuario());
        if (esPropio && !resultado.hasFieldErrors("estado") && !Usuario.ACTIVO.equals(form.getEstado())) {
            resultado.rejectValue("estado", "estado.propio", "No puedes dar de baja tu propio usuario");
        }
        if (esPropio && !resultado.hasFieldErrors("perfil") && !Usuario.ADMINISTRADOR.equals(form.getPerfil())) {
            resultado.rejectValue("perfil", "perfil.propio", "No puedes quitarte tu propio perfil de administrador");
        }
        if (resultado.hasErrors()) {
            cargarCombos(model);
            return "usuarios/form";
        }

        Usuario guardado = servicio.guardar(form);
        if (esPropio) {
            sesion.setAttribute(UsuarioSesion.ATRIBUTO, new UsuarioSesion(guardado));   // refresca el nombre mostrado
        }
        ra.addFlashAttribute("mensaje", esNuevo ? "Usuario creado correctamente." : "Usuario actualizado correctamente.");
        return "redirect:/usuarios";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Optional<Usuario> u = usuarios.findById(id);
        if (u.isEmpty()) {
            ra.addFlashAttribute("error", "El usuario no existe.");
            return "redirect:/usuarios";
        }
        model.addAttribute("usuarioForm", servicio.aFormulario(u.get()));
        cargarCombos(model);
        return "usuarios/form";
    }

    /** Dar de baja: el usuario pasa a INACTIVO y ya no puede ingresar. */
    @PostMapping("/{id}/baja")
    public String baja(@PathVariable Integer id,
                       @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion actual, RedirectAttributes ra) {
        if (id.equals(actual.getIdUsuario())) {
            ra.addFlashAttribute("error", "No puedes dar de baja tu propio usuario.");
        } else if (servicio.cambiarEstado(id, Usuario.INACTIVO)) {
            ra.addFlashAttribute("mensaje", "Usuario dado de baja correctamente.");
        } else {
            ra.addFlashAttribute("error", "El usuario no existe.");
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/alta")
    public String alta(@PathVariable Integer id, RedirectAttributes ra) {
        if (servicio.cambiarEstado(id, Usuario.ACTIVO)) {
            ra.addFlashAttribute("mensaje", "Usuario reactivado correctamente.");
        } else {
            ra.addFlashAttribute("error", "El usuario no existe.");
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Integer id,
                           @SessionAttribute(name = UsuarioSesion.ATRIBUTO) UsuarioSesion actual, RedirectAttributes ra) {
        if (id.equals(actual.getIdUsuario())) {
            ra.addFlashAttribute("error", "No puedes eliminar tu propio usuario.");
            return "redirect:/usuarios";
        }
        try {
            usuarios.deleteById(id);
            ra.addFlashAttribute("mensaje", "Usuario eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo eliminar el usuario. Puedes darlo de baja.");
        }
        return "redirect:/usuarios";
    }

    private void cargarCombos(Model model) {
        model.addAttribute("perfiles", List.of(Usuario.CLIENTE, Usuario.ADMINISTRADOR));
        model.addAttribute("estados", List.of(Usuario.ACTIVO, Usuario.INACTIVO));
    }
}
