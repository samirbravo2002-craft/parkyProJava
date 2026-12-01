package com.example.ejercicio.parqueadero.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Devuelve SOLO el bloque del dashboard. El navegador lo pide cada 15 segundos
 * para que los cupos y el dinero se actualicen sin recargar la página.
 * El objeto "dash" que pinta el fragmento lo agrega ModeloGlobal a todas las respuestas,
 * por eso este método no necesita cargar nada.
 * Quien lo llama: el script del fragmento "scripts" en templates/fragments/layout.html.
 */
@Controller
public class DashboardController {

    // "archivo :: fragmento" -> Thymeleaf devuelve solo el bloque th:fragment="dashboard"
    @GetMapping("/dashboard/fragmento")
    public String fragmento() {
        return "fragments/layout :: dashboard";
    }
}
