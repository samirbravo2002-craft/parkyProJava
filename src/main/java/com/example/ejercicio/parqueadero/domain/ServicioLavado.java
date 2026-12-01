package com.example.ejercicio.parqueadero.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * ENTIDAD ServicioLavado: tabla "servicio_lavado" (servicio complementario).
 * @Data (Lombok) genera getters, setters, equals, hashCode y toString al compilar.
 */
@Data
@Entity
@Table(name = "servicio_lavado")
public class ServicioLavado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio_lavado")
    private Integer idServicioLavado;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 30, message = "Máximo 30 caracteres")
    @Column(name = "nombre_servicio_lavado", nullable = false, length = 30)
    private String nombre;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_tipo_vehiculo")
    private TipoVehiculo tipoVehiculo;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 200, message = "Máximo 200 caracteres")
    @Column(name = "descripcion_servicio_lavado", nullable = false, length = 200)
    private String descripcion;

    @NotNull(message = "El costo es obligatorio")
    @PositiveOrZero(message = "El costo no puede ser negativo")
    @Column(name = "costo_servicio_lavado", nullable = false, columnDefinition = "numeric(12,2)")
    private Double costo;

    @Column(name = "estado_servicio_lavado")
    private Boolean estado = true;

    // true si está activo. Un estado NULL en la base también se toma como activo
    public boolean isActivo() {
        return !Boolean.FALSE.equals(estado);
    }
}
