package com.example.parkypro.control.service;

import java.util.List;

import com.example.parkypro.control.domain.Limpiador;

/**
 * Contrato del servicio de limpiadores (lo implementa LimpiadorService).
 */
public interface ILimpiadorService {

    List<Limpiador> listarLimpiadores();

    Limpiador buscarLimpiadorPorId(Integer id_limpiador);

    // Lanza IllegalArgumentException si el correo o el documento ya están en uso
    void guardarLimpiador(Limpiador limpiador);

    // true = se eliminó ; false = tenía reservas y solo se desactivó
    boolean eliminarLimpiador(Integer id_limpiador);
}
