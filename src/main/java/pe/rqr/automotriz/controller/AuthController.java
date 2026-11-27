package pe.rqr.automotriz.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.rqr.automotriz.model.Usuario;
import pe.rqr.automotriz.model.UsuarioForm;
import pe.rqr.automotriz.security.UsuarioSesion;
import pe.rqr.automotriz.service.UsuarioService;


@Controller
public class AuthController {

    private final UsuarioService servicio;

    public AuthController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    // ------------------------------ LOGIN ------------------------------

    @GetMapping("/login")
    public String login(HttpSession sesion) {
        UsuarioSesion u = (UsuarioSesion) sesion.getAttribute(UsuarioSesion.ATRIBUTO);
        return u != null ? "redirect:" + u.rutaInicio() : "login";
    }

    /** Valida usuario y clave  */
    @PostMapping("/login")
    public String ingresar(@RequestParam String usuario, @RequestParam String clave,
                           HttpServletRequest request, Model model) {
        try {
            Usuario u = servicio.autenticar(usuario, clave);
            request.getSession().invalidate();      // sesión nueva al ingresar
            HttpSession sesion = request.getSession(true);
            UsuarioSesion datos = new UsuarioSesion(u);
            sesion.setAttribute(UsuarioSesion.ATRIBUTO, datos);
            return "redirect:" + datos.rutaInicio();
        } catch (UsuarioService.AutenticacionException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("usuario", usuario);
            return "login";
        }
    }

    @PostMapping("/logout")
    public String salir(HttpSession sesion, RedirectAttributes ra) {
        sesion.invalidate();
        return "redirect:/login";
    }

    // ----------------------------- REGISTRO ----------------------------

    @GetMapping("/registro")
    public String registro(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        return "registro";
    }

    /** Registra al usuario; valida que el DNI y el usuario no existan. */
    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("usuarioForm") UsuarioForm form, BindingResult resultado,
                            RedirectAttributes ra) {
        form.setIdUsuario(null);
        form.setEstado(Usuario.ACTIVO);       // el registro público siempre entra como ACTIVO
        servicio.validar(form, true, true, resultado);
        if (resultado.hasErrors()) {
            return "registro";
        }
        servicio.guardar(form);
        ra.addFlashAttribute("mensaje", "Registro exitoso. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }
}
