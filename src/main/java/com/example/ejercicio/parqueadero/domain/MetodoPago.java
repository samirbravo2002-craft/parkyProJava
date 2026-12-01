package com.example.ejercicio.parqueadero.domain;

import com.example.ejercicio.shared.util.Texto;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * ENTIDAD MetodoPago: tabla "metodo_pago" (Efectivo, Tarjeta, Nequi...).
 * Los botones de pago de "Nueva reserva" salen de esta tabla.
 * @Data (Lombok) genera getters, setters, equals, hashCode y toString al compilar.
 */
@Data
@Entity
@Table(name = "metodo_pago")
public class MetodoPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_metodo_pago")
    private Integer idMetodoPago;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 20, message = "Máximo 20 caracteres")
    @Column(name = "nombre_metodo_pago", nullable = false, length = 20)
    private String nombre;

    @Column(name = "estado_metodo_pago")
    private Boolean estado = true;

    // true si está activo. Un estado NULL en la base también se toma como activo
    public boolean isActivo() {
        return !Boolean.FALSE.equals(estado);
    }

    // En efectivo se pide el monto recibido para calcular el cambio
    public boolean isEfectivo() {
        return Texto.sinTildes(nombre).toLowerCase().contains("efectivo");
    }
}
