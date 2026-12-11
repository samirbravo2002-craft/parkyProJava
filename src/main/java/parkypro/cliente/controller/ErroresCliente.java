package parkypro.cliente.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Solo para los controladores del módulo cliente (basePackages).
 * Si un error de las reglas se escapa de un controlador (por ejemplo, el usuario tiene el
 * rol CLIENTE pero no tiene fila en la tabla cliente), se muestra un aviso en vez de un error 500.
 */
@ControllerAdvice(basePackages = "parkypro.cliente")
public class ErroresCliente {

    @ExceptionHandler(IllegalArgumentException.class)
    public String aviso(IllegalArgumentException e, Model model) {
        model.addAttribute("error", e.getMessage());
        return "cliente/aviso";
    }
}
