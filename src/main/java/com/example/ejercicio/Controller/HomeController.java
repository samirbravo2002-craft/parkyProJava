package com.example.ejercicio.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.ejercicio.domain.Cliente;
import com.example.ejercicio.domain.Limpiador;
import com.example.ejercicio.dto.ClienteForm;
import com.example.ejercicio.service.IClienteService;
import com.example.ejercicio.service.ILimpiadorService;

import jakarta.validation.Valid;

/**
 * Sección "Agregar": clientes y limpiadores (ver, crear, editar, eliminar).
 * El usuarioActual y el dashboard los agrega ModeloGlobal a todas las pantallas.
 *
 * Patrón que siguen los métodos:
 *  - GET  -> carga datos en el Model y devuelve el nombre de la plantilla (templates/xxx.html).
 *  - POST -> guarda o elimina y hace "redirect:" (patrón Post/Redirect/Get) para que
 *            recargar la página no repita la acción. Los avisos viajan como flash
 *            attributes ("ok" / "error") y los muestra el fragmento "mensajes" del layout.
 * También atiende GET /login (la pantalla de inicio de sesión).
 */
@Controller
public class HomeController {

    @Autowired
    private IClienteService clienteService;

    @Autowired
    private ILimpiadorService limpiadorService;

    // Página de inicio pública (templates/inicio.html). Se ve con o sin sesión
    @GetMapping("/")
    public String index() {
        return "inicio";
    }

    // Lista de clientes y de limpiadores (templates/agregar.html)
    @GetMapping("/agregar")
    public String agregar(Model model) {
        model.addAttribute("listaClientes", clienteService.listarClientes());
        model.addAttribute("listaLimpiadores", limpiadorService.listarLimpiadores());
        return "agregar";
    }

    // ===================== CLIENTE =====================

    // Ficha de un cliente con sus vehículos (templates/detalle.html). id = número de documento
    @GetMapping("/detalle")
    public String detalle(@RequestParam("id") Integer id, Model model) {
        Cliente cliente = clienteService.buscarClientePorId(id);
        if (cliente == null) {
            return "redirect:/agregar";
        }
        model.addAttribute("cliente", cliente);
        model.addAttribute("vehiculos", clienteService.vehiculosDelCliente(id));
        return "detalle";
    }

    // Formulario vacío (templates/form.html). ClienteForm.nuevo = true
    @GetMapping("/nuevoCliente")
    public String nuevoCliente(Model model) {
        model.addAttribute("cliente", new ClienteForm());
        return "form";
    }

    // Mismo formulario, precargado con los datos del cliente (nuevo = false)
    @GetMapping("/editarCliente")
    public String editarCliente(@RequestParam("id") Integer id, Model model) {
        Cliente cliente = clienteService.buscarClientePorId(id);
        if (cliente == null) {
            return "redirect:/agregar";
        }
        model.addAttribute("cliente", ClienteForm.desde(cliente));
        return "form";
    }

    // Crea o actualiza un cliente.
    // @Valid revisa las anotaciones de ClienteForm (@NotBlank, @Email...); si algo falla se
    // vuelve a mostrar el formulario con los errores. Los errores de negocio (documento o
    // correo repetido) llegan como IllegalArgumentException desde ClienteService.
    // BindingResult debe ir justo después del objeto validado.
    @PostMapping("/guardarCliente")
    public String guardarCliente(@Valid @ModelAttribute("cliente") ClienteForm cliente,
                                 BindingResult resultado, RedirectAttributes ra) {
        validarContrasenia(cliente, resultado);
        if (resultado.hasErrors()) {
            return "form";
        }
        try {
            clienteService.guardarCliente(cliente);
        } catch (IllegalArgumentException e) {
            resultado.reject("cliente", e.getMessage());
            return "form";
        } catch (DataIntegrityViolationException e) {
            resultado.reject("cliente", "No se pudo guardar: revisa que el documento y el correo no estén repetidos.");
            return "form";
        }
        ra.addFlashAttribute("ok", "Cliente guardado.");
        return "redirect:/agregar";
    }

    // Reglas de la contraseña del cliente:
    //  - obligatoria al crear; al editar, vacía = se conserva la actual
    //  - 8 a 64 caracteres, con al menos una letra y un número
    //  - la confirmación debe ser igual
    private void validarContrasenia(ClienteForm f, BindingResult resultado) {
        String clave = f.getContrasenia();
        if (clave == null || clave.isEmpty()) {
            if (f.isNuevo()) {
                resultado.rejectValue("contrasenia", "requerida", "Escribe la contraseña");
            }
            return;
        }
        if (clave.length() < 8 || clave.length() > 64) {
            resultado.rejectValue("contrasenia", "largo", "Debe tener entre 8 y 64 caracteres");
        } else if (!clave.matches(".*[A-Za-zÁÉÍÓÚÜÑáéíóúüñ].*") || !clave.matches(".*[0-9].*")) {
            resultado.rejectValue("contrasenia", "formato", "Debe tener al menos una letra y un número");
        }
        if (!clave.equals(f.getConfirmarContrasenia())) {
            resultado.rejectValue("confirmarContrasenia", "distinta", "Las contraseñas no coinciden");
        }
    }

    // Elimina un cliente; ClienteService lo impide si tiene vehículos o reservas
    @PostMapping("/eliminarCliente")
    public String eliminarCliente(@RequestParam("id") Integer id, RedirectAttributes ra) {
        try {
            clienteService.eliminarCliente(id);
            ra.addFlashAttribute("ok", "Cliente eliminado.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "No se puede eliminar: el cliente tiene registros asociados.");
        }
        return "redirect:/agregar";
    }

    // ===================== LIMPIADOR =====================

    // Ficha de un limpiador (templates/detalleLimp.html)
    @GetMapping("/detalleLimp")
    public String detalleLimp(@RequestParam("id") Integer id, Model model) {
        Limpiador limpiador = limpiadorService.buscarLimpiadorPorId(id);
        if (limpiador == null) {
            return "redirect:/agregar";
        }
        model.addAttribute("limpiador", limpiador);
        return "detalleLimp";
    }

    // Formulario vacío de limpiador (templates/formLimp.html). Aquí sí se usa la entidad directamente
    @GetMapping("/nuevoLimpiador")
    public String nuevoLimpiador(Model model) {
        model.addAttribute("limpiador", new Limpiador());
        return "formLimp";
    }

    // Mismo formulario con los datos del limpiador (idLimpiador va oculto en el form)
    @GetMapping("/editarLimpiador")
    public String editarLimpiador(@RequestParam("id") Integer id, Model model) {
        Limpiador limpiador = limpiadorService.buscarLimpiadorPorId(id);
        if (limpiador == null) {
            return "redirect:/agregar";
        }
        model.addAttribute("limpiador", limpiador);
        return "formLimp";
    }

    // Crea o actualiza un limpiador; un correo repetido se marca como error en el campo "correo"
    @PostMapping("/guardarLimpiador")
    public String guardarLimpiador(@Valid @ModelAttribute("limpiador") Limpiador limpiador,
                                   BindingResult resultado, RedirectAttributes ra) {
        // Solo el pasaporte puede llevar letras; los demás documentos son solo números
        String doc = limpiador.getNumeroDocumento();
        if (doc != null && !"PAS".equals(limpiador.getTipoDocumento()) && !doc.matches("^[0-9]{3,20}$")) {
            resultado.rejectValue("numeroDocumento", "numeroDocumento", "Solo números (solo el pasaporte admite letras)");
        }
        if (resultado.hasErrors()) {
            return "formLimp";
        }
        try {
            limpiadorService.guardarLimpiador(limpiador);
        } catch (IllegalArgumentException e) {
            resultado.rejectValue("correo", "correo", e.getMessage());
            return "formLimp";
        } catch (DataIntegrityViolationException e) {
            resultado.reject("limpiador", "No se pudo guardar: revisa que el correo no esté repetido.");
            return "formLimp";
        }
        ra.addFlashAttribute("ok", "Limpiador guardado.");
        return "redirect:/agregar";
    }

    // Elimina un limpiador (si la base tiene registros que lo usan, se muestra un error)
    @PostMapping("/eliminarLimpiador")
    public String eliminarLimpiador(@RequestParam("id") Integer id, RedirectAttributes ra) {
        try {
            limpiadorService.eliminarLimpiador(id);
            ra.addFlashAttribute("ok", "Limpiador eliminado.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "No se puede eliminar: el limpiador tiene registros asociados.");
        }
        return "redirect:/agregar";
    }

    // Muestra templates/login.html (el archivo debe llamarse en minúscula)
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
