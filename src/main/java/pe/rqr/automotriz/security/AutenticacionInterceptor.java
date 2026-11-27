package pe.rqr.automotriz.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protege las páginas: sin sesión se va al login, y cada perfil solo entra a su ambiente
 * (administrador: /admin, /usuarios, /clientes, /citas — cliente: /portal).
 */
public class AutenticacionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        // las páginas privadas no deben quedar en caché (botón "atrás" después de cerrar sesión)
        res.setHeader("Cache-Control", "no-store");

        HttpSession sesion = req.getSession(false);
        UsuarioSesion u = sesion == null ? null : (UsuarioSesion) sesion.getAttribute(UsuarioSesion.ATRIBUTO);
        String base = req.getContextPath();
        if (u == null) {
            res.sendRedirect(base + "/login");
            return false;
        }

        String ruta = req.getRequestURI().substring(base.length());
        boolean zonaAdmin = ruta.startsWith("/admin") || ruta.startsWith("/usuarios")
                || ruta.startsWith("/clientes") || ruta.startsWith("/citas");
        boolean zonaCliente = ruta.startsWith("/portal");

        if ((zonaAdmin && !u.esAdministrador()) || (zonaCliente && u.esAdministrador())) {
            res.sendRedirect(base + u.rutaInicio());
            return false;
        }
        return true;
    }
}
