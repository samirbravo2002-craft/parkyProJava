package com.example.ejercicio.parqueadero.service;

import java.util.List;

import com.example.ejercicio.parqueadero.domain.Cliente;
import com.example.ejercicio.parqueadero.domain.Vehiculo;
import com.example.ejercicio.parqueadero.dto.ClienteForm;

/**
 * Contrato del servicio de clientes (lo implementa ClienteService).
 * Los controladores dependen de la interfaz y no de la clase: así se puede cambiar la
 * implementación sin tocar los controladores.
 */
public interface IClienteService {

    List<Cliente> listarClientes();

    Cliente buscarClientePorId(Integer noDocumento);

    // Lanza IllegalArgumentException con un mensaje listo para mostrar si algo está mal
    void guardarCliente(ClienteForm form);

    // Lanza IllegalStateException si el cliente tiene vehículos o reservas
    void eliminarCliente(Integer noDocumento);

    List<Vehiculo> vehiculosDelCliente(Integer noDocumento);
}
