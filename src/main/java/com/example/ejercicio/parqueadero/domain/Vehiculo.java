package com.example.ejercicio.parqueadero.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * ENTIDAD Vehiculo: tabla "vehiculo". La llave es la placa.
 * Si al hacer una reserva la placa no existe, se crea aquí con el tipo elegido (sin cliente).
 * @Data (Lombok) genera getters, setters, equals, hashCode y toString al compilar.
 */
@Data
@Entity
@Table(name = "vehiculo")
public class Vehiculo {

    @Id
    @NotBlank(message = "La placa es obligatoria")
    @Size(max = 10, message = "Máximo 10 caracteres")
    @Column(name = "placa_vehiculo", length = 10)
    private String placa;

    // Opcional: los vehículos de personas no registradas no tienen cliente
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "no_documento_cliente")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_tipo_vehiculo")
    private TipoVehiculo tipoVehiculo;

    @Size(max = 11, message = "Máximo 11 caracteres")
    @Column(name = "color_vehiculo", length = 11)
    private String color;

    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "marca_vehiculo", length = 20)
    private String marca;

    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "modelo_vehiculo", length = 20)
    private String modelo;

    @Column(name = "estado_vehiculo")
    private Boolean estado = true;

    // true si está activo. Un estado NULL en la base también se toma como activo
    public boolean isActivo() {
        return !Boolean.FALSE.equals(estado);
    }
}
