package parkypro.shared.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import parkypro.control.dao.UsuarioDao;
import parkypro.control.domain.Usuario;
import parkypro.control.service.IDashboardService;

/**
 * Agrega a TODAS las pantallas los datos que necesita el encabezado:
 * el dashboard (cupos e ingresos), el usuario actual y sus permisos.
 *
 * Cómo funciona: @ControllerAdvice aplica esta clase a todos los controladores, y el
 * método marcado con @ModelAttribute se ejecuta ANTES de cada método de controlador.
 * Así ninguna pantalla tiene que acordarse de cargar estos datos.
 *
 * Variables que quedan disponibles en las plantillas:
 *   dash          -> DashboardResumen (cupos por tipo, ingresos y reservas de hoy)
 *   usuarioActual -> "Nombre Apellido (Administrador|Controlador)"
 *   esAdmin       -> true si el rol es ADMINISTRADOR
 *   puedeOperar   -> true si es ADMINISTRADOR o CONTROLADOR (muestra Reservas y Servicios)
 *   esCliente     -> true si el rol es CLIENTE (para él no se carga "dash")
 */
@ControllerAdvice
public class ModeloGlobal {

    @Autowired
    private IDashboardService dashboardService;

    @Autowired
    private UsuarioDao usuarioDao;

    // authentication = usuario que inició sesión (lo inyecta Spring Security)
    @ModelAttribute
    public void datosComunes(Model model, Authentication authentication) {

        // En /login no hay sesión: no hay nada que calcular
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return;
        }

        // Los roles llegan como "ROLE_..." (ver UsuarioDetailService.loadUserByUsername)
        boolean esAdmin = false;
        boolean esControlador = false;
        boolean esCliente = false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (authority.getAuthority().equals("ROLE_ADMINISTRADOR")) {
                esAdmin = true;
            }
            if (authority.getAuthority().equals("ROLE_CONTROLADOR")) {
                esControlador = true;
            }
            if (authority.getAuthority().equals("ROLE_CLIENTE")) {
                esCliente = true;
            }
        }

        // Se muestra el nombre de la persona en vez del correo
        String nombre = usuarioDao.findFirstByCorreoIgnoreCase(authentication.getName())
                .map(Usuario::getNombreCompleto)
                .filter(n -> !n.isBlank())
                .orElse(authentication.getName());

        model.addAttribute("esCliente", esCliente);

        // El cliente no ve el dashboard (tiene los ingresos del parqueadero)
        if (esCliente) {
            model.addAttribute("usuarioActual", nombre + " (Cliente)");
            model.addAttribute("esAdmin", false);
            model.addAttribute("puedeOperar", false);
            return;
        }

        model.addAttribute("dash", dashboardService.obtener());
        model.addAttribute("usuarioActual", nombre + (esAdmin ? " (Administrador)" : " (Controlador)"));
        model.addAttribute("esAdmin", esAdmin);
        // ADMINISTRADOR y CONTROLADOR pueden operar todo el módulo
        model.addAttribute("puedeOperar", esAdmin || esControlador);
    }
}
