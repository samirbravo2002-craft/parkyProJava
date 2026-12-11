package parkypro.cliente.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import parkypro.cliente.dto.ReservaClienteForm;
import parkypro.cliente.service.IPortalClienteService;
import parkypro.control.domain.Reserva;
import parkypro.control.service.ICatalogoService;

/**
 * Módulo cliente, sección "Mis reservas". Todas las rutas empiezan por /cliente/reservas
 * (SecurityConfig solo deja entrar al rol CLIENTE):
 *   GET  /cliente/reservas               -> historial de MIS reservas (pantalla de inicio del cliente)
 *   GET  /cliente/reservas/nueva         -> formulario de nueva reserva con mis vehículos
 *   POST /cliente/reservas/guardar       -> crea la reserva (usa las reglas del módulo control)
 *   GET  /cliente/reservas/voucher/{id}  -> comprobante de una de MIS reservas
 */
@Controller
@RequestMapping("/cliente/reservas")
public class MisReservasController {

    @Autowired
    private IPortalClienteService portalService;

    @Autowired
    private ICatalogoService catalogoService;

    @GetMapping
    public String historial(Authentication auth, Model model) {
        model.addAttribute("reservas", portalService.misReservas(auth.getName()));
        return "cliente/reservas";
    }

    @GetMapping("/nueva")
    public String nueva(Authentication auth, Model model) {
        model.addAttribute("form", new ReservaClienteForm());
        cargarCatalogos(auth, model);
        return "cliente/reserva-nueva";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") ReservaClienteForm form, Authentication auth,
                          Model model, RedirectAttributes ra) {
        try {
            Reserva reserva = portalService.crearReserva(auth.getName(), form);
            if (form.getReferenciaPago() != null && !form.getReferenciaPago().isBlank()) {
                String ref = form.getReferenciaPago().trim();
                ra.addFlashAttribute("referenciaPago", ref.length() > 120 ? ref.substring(0, 120) : ref);
            }
            ra.addFlashAttribute("ok", "Reserva " + reserva.getCodigoVoucher() + " generada.");
            return "redirect:/cliente/reservas/voucher/" + reserva.getIdReserva();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            cargarCatalogos(auth, model);
            return "cliente/reserva-nueva";
        }
    }

    @GetMapping("/voucher/{id}")
    public String voucher(@PathVariable("id") Integer id, Authentication auth,
                          Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("reserva", portalService.miReserva(auth.getName(), id));
            return "cliente/reserva-voucher";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cliente/reservas";
        }
    }

    // Listas que necesita reserva-nueva.html. Se usa al abrir y al mostrar errores
    private void cargarCatalogos(Authentication auth, Model model) {
        model.addAttribute("vehiculos", portalService.misVehiculosActivos(auth.getName()));
        model.addAttribute("serviciosParqueadero", catalogoService.listarServiciosParqueaderoActivos());
        model.addAttribute("serviciosLavado", catalogoService.listarServiciosLavadoActivos());
        model.addAttribute("metodosPago", catalogoService.listarMetodosPagoActivos());
    }
}
