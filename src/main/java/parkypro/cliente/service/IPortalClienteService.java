package parkypro.cliente.service;

import java.util.List;

import parkypro.cliente.dto.ReservaClienteForm;
import parkypro.cliente.dto.VehiculoForm;
import parkypro.control.domain.Cliente;
import parkypro.control.domain.Reserva;
import parkypro.control.domain.Vehiculo;

/**
 * Contrato del servicio del módulo cliente (lo implementa PortalClienteService).
 * Todos los métodos reciben el correo del usuario que inició sesión
 * (authentication.getName()) y solo devuelven o modifican lo que es de ESE cliente.
 * Los errores se lanzan como IllegalArgumentException con un mensaje listo para mostrar.
 */
public interface IPortalClienteService {

    Cliente clienteActual(String correo);

    // ---------- Vehículos ----------
    List<Vehiculo> misVehiculos(String correo);

    // Solo los activos (los que se pueden usar para reservar)
    List<Vehiculo> misVehiculosActivos(String correo);

    // Lanza IllegalArgumentException si la placa no es del cliente
    Vehiculo miVehiculo(String correo, String placa);

    void agregarVehiculo(String correo, VehiculoForm form);

    void editarVehiculo(String correo, VehiculoForm form);

    // true = se eliminó ; false = tenía reservas y solo se desactivó
    boolean eliminarVehiculo(String correo, String placa);

    void activarVehiculo(String correo, String placa);

    // ---------- Reservas ----------
    List<Reserva> misReservas(String correo);

    // Lanza IllegalArgumentException si la reserva no es del cliente
    Reserva miReserva(String correo, Integer idReserva);

    Reserva crearReserva(String correo, ReservaClienteForm form);
}
