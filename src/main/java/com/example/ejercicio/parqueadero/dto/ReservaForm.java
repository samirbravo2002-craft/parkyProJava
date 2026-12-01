package com.example.ejercicio.parqueadero.dto;

import java.math.BigDecimal;

import lombok.Data;

/**
 * Datos que llegan del formulario "Nueva reserva".
 * No es una entidad: ReservaService la convierte en Reserva + Vehiculo + ComprobantePago validando todo.
 */
@Data
public class ReservaForm {

    // Se limpia en ReservaService: mayúsculas y solo letras/números (5 a 7)
    private String placa;
    private Integer idTipoVehiculo;
    // Llave del servicio elegido en el select del formulario
    private Integer idServicioParqueadero;

    // Solo si se elige lavado: el servicio y el limpiador que lo hace
    private Integer idServicioLavado;
    private Integer idLimpiador;

    // Pago (id de la tabla metodo_pago)
    private Integer idMetodoPago;

    // Solo informativos para el voucher (la tabla comprobante_pago no los guarda)
    private BigDecimal montoRecibido;
    private String referenciaPago;
}
