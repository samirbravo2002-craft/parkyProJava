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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import parkypro.cliente.dto.VehiculoForm;
import parkypro.cliente.service.IPortalClienteService;
import parkypro.control.domain.Vehiculo;
import parkypro.control.service.ICatalogoService;

/**
 * Módulo cliente, sección "Mis vehículos". Todas las rutas empiezan por /cliente/vehiculos
 * (SecurityConfig solo deja entrar al rol CLIENTE):
 *   GET  /cliente/vehiculos                -> lista de mis vehículos
 *   GET  /cliente/vehiculos/nuevo          -> formulario vacío
 *   GET  /cliente/vehiculos/editar/{placa} -> formulario con los datos del vehículo
 *   POST /cliente/vehiculos/guardar        -> agrega o edita (campo oculto "editando")
 *   POST /cliente/vehiculos/eliminar       -> elimina, o desactiva si tiene reservas
 *   POST /cliente/vehiculos/activar        -> vuelve a activar un vehículo
 * authentication.getName() es el correo del cliente; las reglas están en PortalClienteService.
 */
@Controller
@RequestMapping("/cliente/vehiculos")
public class MisVehiculosController {

    @Autowired
    private IPortalClienteService portalService;

    @Autowired
    private ICatalogoService catalogoService;

    @GetMapping
    public String lista(Authentication auth, Model model) {
        model.addAttribute("vehiculos", portalService.misVehiculos(auth.getName()));
        return "cliente/vehiculos";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        return mostrarForm(model, new VehiculoForm(), false);
    }

    @GetMapping("/editar/{placa}")
    public String editar(@PathVariable("placa") String placa, Authentication auth,
                         Model model, RedirectAttributes ra) {
        try {
            Vehiculo v = portalService.miVehiculo(auth.getName(), placa);
            VehiculoForm f = new VehiculoForm();
            f.setPlaca(v.getPlaca());
            f.setIdTipoVehiculo(v.getTipoVehiculo() == null ? null : v.getTipoVehiculo().getIdTipoVehiculo());
            f.setColor(v.getColor());
            f.setMarca(v.getMarca());
            f.setModelo(v.getModelo());
            return mostrarForm(model, f, true);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cliente/vehiculos";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") VehiculoForm form,
                          @RequestParam(value = "editando", defaultValue = "false") boolean editando,
                          Authentication auth, Model model, RedirectAttributes ra) {
        try {
            if (editando) {
                portalService.editarVehiculo(auth.getName(), form);
                ra.addFlashAttribute("ok", "Vehículo actualizado.");
            } else {
                portalService.agregarVehiculo(auth.getName(), form);
                ra.addFlashAttribute("ok", "Vehículo agregado.");
            }
            return "redirect:/cliente/vehiculos";
        } catch (IllegalArgumentException e) {
            // Se vuelve a mostrar el formulario con lo que el cliente ya había escrito
            model.addAttribute("error", e.getMessage());
            return mostrarForm(model, form, editando);
        }
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam("placa") String placa, Authentication auth, RedirectAttributes ra) {
        try {
            boolean borrado = portalService.eliminarVehiculo(auth.getName(), placa);
            ra.addFlashAttribute("ok", borrado
                    ? "Vehículo eliminado."
                    : "El vehículo tiene reservas, así que no se borró: quedó inactivo.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cliente/vehiculos";
    }

    @PostMapping("/activar")
    public String activar(@RequestParam("placa") String placa, Authentication auth, RedirectAttributes ra) {
        try {
            portalService.activarVehiculo(auth.getName(), placa);
            ra.addFlashAttribute("ok", "Vehículo activado.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cliente/vehiculos";
    }

    private String mostrarForm(Model model, VehiculoForm form, boolean editando) {
        model.addAttribute("form", form);
        model.addAttribute("editando", editando);
        model.addAttribute("tipos", catalogoService.listarTiposActivos());
        return "cliente/vehiculo-form";
    }
}
