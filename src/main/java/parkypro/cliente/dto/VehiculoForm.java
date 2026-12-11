package parkypro.cliente.dto;

import lombok.Data;

/**
 * Datos del formulario "Mi vehículo" (agregar o editar).
 * No es una entidad: PortalClienteService la valida y la convierte en Vehiculo.
 * Al editar, la placa no cambia (es la llave de la tabla vehiculo).
 */
@Data
public class VehiculoForm {

    // Se limpia en el servicio: mayúsculas y solo letras/números (5 a 7)
    private String placa;
    private Integer idTipoVehiculo;
    private String color;
    private String marca;
    private String modelo;
}
