package parkypro.cliente.dto;

import lombok.Data;

/**
 * Datos del formulario "Nueva reserva" del cliente.
 * Es más pequeño que el ReservaForm del módulo control: el cliente solo elige uno de SUS
 * vehículos, los servicios y el método de pago. El limpiador lo asigna el sistema y el
 * pago en efectivo se hace en el parqueadero (no se escribe monto recibido).
 */
@Data
public class ReservaClienteForm {

    // Placa de uno de los vehículos del cliente
    private String placa;
    private Integer idServicioParqueadero;

    // Opcional: solo si el cliente pide lavado
    private Integer idServicioLavado;

    private Integer idMetodoPago;

    // Opcional: referencia de la transferencia o tarjeta (solo se muestra en el voucher)
    private String referenciaPago;
}
