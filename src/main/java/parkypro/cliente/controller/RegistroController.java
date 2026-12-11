package parkypro.cliente.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import parkypro.control.dto.ClienteForm;
import parkypro.control.service.IClienteService;

/**
 * Módulo cliente: "Crear cuenta" (pública, sin iniciar sesión; ver SecurityConfig).
 *   GET  /registro -> formulario
 *   POST /registro -> crea el usuario (rol CLIENTE) y el cliente, y manda a /login?registrado
 *
 * Reutiliza el ClienteForm y el IClienteService del módulo control: guardarCliente(...) ya
 * crea las dos filas (usuario + cliente), revisa documento y correo repetidos y cifra la
 * contraseña con BCrypt. Aquí solo se valida el formulario y se fuerza que sea un cliente NUEVO.
 */
@Controller
@RequestMapping("/registro")
public class RegistroController {

    @Autowired
    private IClienteService clienteService;

    @GetMapping
    public String formulario(Authentication auth, @ModelAttribute("cliente") ClienteForm cliente) {
        // Quien ya inició sesión no necesita crear otra cuenta
        if (conSesion(auth)) {
            return "redirect:/";
        }
        return "cliente/registro";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("cliente") ClienteForm cliente, BindingResult resultado,
                            Authentication auth, RedirectAttributes ra) {
        if (conSesion(auth)) {
            return "redirect:/";
        }
        // Desde aquí solo se crean cuentas: nunca se edita un cliente que ya existe
        cliente.setNuevo(true);

        validarContrasenia(cliente, resultado);
        if (resultado.hasErrors()) {
            return "cliente/registro";
        }
        try {
            clienteService.guardarCliente(cliente);
        } catch (IllegalArgumentException e) {
            resultado.reject("cliente", e.getMessage());
            return "cliente/registro";
        } catch (DataIntegrityViolationException e) {
            resultado.reject("cliente", "No se pudo crear la cuenta: revisa que el documento y el correo no estén registrados.");
            return "cliente/registro";
        }
        ra.addFlashAttribute("correoRegistrado", cliente.getCorreo().trim().toLowerCase());
        return "redirect:/login?registrado";
    }

    // Mismas reglas que el formulario de clientes del módulo control (HomeController)
    private void validarContrasenia(ClienteForm f, BindingResult resultado) {
        String clave = f.getContrasenia();
        if (clave == null || clave.isEmpty()) {
            resultado.rejectValue("contrasenia", "requerida", "Escribe una contraseña");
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

    private static boolean conSesion(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }
}
