package com.example.parkypro.control.controller;

import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import com.example.parkypro.control.domain.Cliente;
import com.example.parkypro.control.domain.Limpiador;
import com.example.parkypro.control.domain.Usuario;
import com.example.parkypro.control.dto.ClienteForm;
import com.example.parkypro.control.service.IClienteService;
import com.example.parkypro.control.service.ILimpiadorService;



@Controller
public class HomeController {

    @Autowired
    private IClienteService clienteService;

    @Autowired
    private ILimpiadorService limpiadorService;

    // Página de inicio pública (templates/inicio.html). Se ve con o sin sesión
    @GetMapping("/")
    public String index() {
        return "control/inicio";
    }

    @GetMapping("/agregar")
    public String agregar(Model model) {
        model.addAttribute("listaClientes", clienteService.listarClientes());
        model.addAttribute("listaLimpiadores", limpiadorService.listarLimpiadores());
        return "control/agregar";
    }

    @GetMapping("/detalle")
    public String detalle(@RequestParam("id") Integer id, Model model) {
        Cliente cliente = clienteService.buscarClientePorId(id);
        if (cliente == null) {
            return "redirect:/agregar";
        }
        model.addAttribute("cliente", cliente);
        model.addAttribute("vehiculos", clienteService.vehiculosDelCliente(id));
        return "control/detalle";
    }

    @GetMapping("/nuevoCliente")
    public String nuevoCliente(Model model) {
        model.addAttribute("cliente", new ClienteForm());
        return "control/form";
    }

    @GetMapping("/editarCliente")
    public String editarCliente(@RequestParam("id") Integer id, Model model) {
        Cliente cliente = clienteService.buscarClientePorId(id);
        if (cliente == null) {
            return "redirect:/agregar";
        }
        model.addAttribute("cliente", ClienteForm.desde(cliente));
        return "control/form";
    }

    @PostMapping("/guardarCliente")
    public String guardarCliente(@Valid @ModelAttribute("cliente") ClienteForm cliente,
                                 BindingResult resultado, RedirectAttributes ra) {
        validarContrasenia(cliente, resultado);
        if (resultado.hasErrors()) {
            return "control/form";
        }
        try {
            clienteService.guardarCliente(cliente);
        } catch (IllegalArgumentException e) {
            resultado.reject("cliente", e.getMessage());
            return "control/form";
        } catch (DataIntegrityViolationException e) {
            resultado.reject("cliente", "No se pudo guardar: revisa que el documento y el correo no estén repetidos.");
            return "control/form";
        }
        ra.addFlashAttribute("ok", "Cliente guardado.");
        return "redirect:/agregar";
    }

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


    @PostMapping("/eliminarCliente")
    public String eliminarCliente(@RequestParam("id") Integer id, Authentication authentication,
                                  RedirectAttributes ra) {
        if (!esAdmin(authentication)) {
            ra.addFlashAttribute("error", "Solo el administrador puede eliminar clientes.");
            return "redirect:/agregar";
        }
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


    @GetMapping("/detalleLimp")
    public String detalleLimp(@RequestParam("id") Integer id, Model model) {
        Limpiador limpiador = limpiadorService.buscarLimpiadorPorId(id);
        if (limpiador == null) {
            return "redirect:/agregar";
        }
        model.addAttribute("limpiador", limpiador);
        return "control/detalleLimp";
    }

    @GetMapping("/nuevoLimpiador")
    public String nuevoLimpiador(Model model) {
        model.addAttribute("limpiador", new Limpiador());
        return "control/formLimp";
    }

    // Mismo formulario con los datos del limpiador (idLimpiador va oculto en el form)
    @GetMapping("/editarLimpiador")
    public String editarLimpiador(@RequestParam("id") Integer id, Model model) {
        Limpiador limpiador = limpiadorService.buscarLimpiadorPorId(id);
        if (limpiador == null) {
            return "redirect:/agregar";
        }
        model.addAttribute("limpiador", limpiador);
        return "control/formLimp";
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
            return "control/formLimp";
        }
        try {
            limpiadorService.guardarLimpiador(limpiador);
        } catch (IllegalArgumentException e) {
            String campo = e.getMessage().contains("documento") ? "numeroDocumento" : "correo";
            resultado.rejectValue(campo, campo, e.getMessage());
            return "control/formLimp";
        } catch (DataIntegrityViolationException e) {
            resultado.reject("limpiador", "No se pudo guardar: revisa que el correo y el documento no estén repetidos.");
            return "control/formLimp";
        }
        ra.addFlashAttribute("ok", "Limpiador guardado.");
        return "redirect:/agregar";
    }

    @PostMapping("/eliminarLimpiador")
    public String eliminarLimpiador(@RequestParam("id") Integer id, Authentication authentication,
                                    RedirectAttributes ra) {
        if (!esAdmin(authentication)) {
            ra.addFlashAttribute("error", "Solo el administrador puede eliminar limpiadores.");
            return "redirect:/agregar";
        }
        try {
            if (limpiadorService.eliminarLimpiador(id)) {
                ra.addFlashAttribute("ok", "Limpiador eliminado.");
            } else {
                ra.addFlashAttribute("ok", "El limpiador tiene reservas registradas: se desactivó en lugar de eliminarlo.");
            }
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "No se puede eliminar: el limpiador tiene registros asociados.");
        }
        return "redirect:/agregar";
    }


    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/reservas/nueva";
        }
        return "control/login";
    }


    
    @GetMapping("/exportar-excel-cliente")
    public void exportarExcelCliente(HttpServletResponse response) throws IOException {

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=clientes.xlsx");

        List<Cliente> listaC = clienteService.listarClientes();

        try (XSSFWorkbook libroC = new XSSFWorkbook()) {
            XSSFSheet hoja = libroC.createSheet("Clientes");

            String[] titulos = {"Documento", "Tipo documento", "Nombre", "Apellido", "Correo", "Celular", "Estado"};
            Row filaTitulo = hoja.createRow(0);
            for (int i = 0; i < titulos.length; i++) {
                filaTitulo.createCell(i).setCellValue(titulos[i]);
            }

            int numeroFila = 1;
            for (Cliente cliente : listaC) {
                Usuario u = cliente.getUsuario();
                Row fila = hoja.createRow(numeroFila);
                fila.createCell(0).setCellValue(cliente.getNoDocumento() == null ? "" : String.valueOf(cliente.getNoDocumento()));
                fila.createCell(1).setCellValue(u == null ? "" : texto(u.getTipoDocumento()));
                fila.createCell(2).setCellValue(u == null ? "" : texto(u.getNombre()));
                fila.createCell(3).setCellValue(u == null ? "" : texto(u.getApellido()));
                fila.createCell(4).setCellValue(u == null ? "" : texto(u.getCorreo()));
                fila.createCell(5).setCellValue(u == null ? "" : texto(u.getCelular()));
                fila.createCell(6).setCellValue(u != null && Boolean.TRUE.equals(u.getEstado()) ? "Activo" : "Inactivo");
                numeroFila++;
            }

            for (int i = 0; i < titulos.length; i++) {
                hoja.autoSizeColumn(i);
            }

            libroC.write(response.getOutputStream());
        }
    }


    




    
    @GetMapping("/exportar-excel-limpiador")
    public void exportarExcelLimpiador(HttpServletResponse response) throws IOException {

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=limpiadores.xlsx");

        List<Limpiador> listaL = limpiadorService.listarLimpiadores();

        try (XSSFWorkbook libroL = new XSSFWorkbook()) {
            XSSFSheet hojaL = libroL.createSheet("Limpiadores");

            String[] titulos = {"Documento", "Tipo documento", "Nombre", "Apellido", "Correo", "Celular", "Estado"};
            Row filaTitulo = hojaL.createRow(0);
            for (int i = 0; i < titulos.length; i++) {
                filaTitulo.createCell(i).setCellValue(titulos[i]);
            }

            int numeroFila = 1;
            // El limpiador NO tiene Usuario: sus datos están directamente en la entidad Limpiador
            for (Limpiador limpiador : listaL) {
                Row fila = hojaL.createRow(numeroFila);
                fila.createCell(0).setCellValue(texto(limpiador.getNumeroDocumento()));
                fila.createCell(1).setCellValue(texto(limpiador.getTipoDocumento()));
                fila.createCell(2).setCellValue(texto(limpiador.getNombre()));
                fila.createCell(3).setCellValue(texto(limpiador.getApellido()));
                fila.createCell(4).setCellValue(texto(limpiador.getCorreo()));
                fila.createCell(5).setCellValue(texto(limpiador.getCelular()));
                fila.createCell(6).setCellValue(Boolean.TRUE.equals(limpiador.getEstado()) ? "Activo" : "Inactivo");
                numeroFila++;
            }

            for (int i = 0; i < titulos.length; i++) {
                hojaL.autoSizeColumn(i);
            }

            libroL.write(response.getOutputStream());
        }
    }



















    private String texto(String valor) {
        return valor == null ? "" : valor;
    }


    private boolean esAdmin(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_ADMINISTRADOR".equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
