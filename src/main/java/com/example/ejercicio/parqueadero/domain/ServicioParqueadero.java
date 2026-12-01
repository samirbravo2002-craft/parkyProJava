package com.example.ejercicio.parqueadero.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * ENTIDAD ServicioParqueadero: tabla "servicio_parqueadero".
 * tipo_cobro solo admite 'HORA', 'DIA' o 'MES' (restricción CHECK del script).
 * El costo es lo que se cobra al generar la reserva.
 * @Data (Lombok) genera getters, setters, equals, hashCode y toString al compilar.
 */
@Data
@Entity
@Table(name = "servicio_parqueadero")
public class ServicioParqueadero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio_parqueadero")
    private Integer idServicioParqueadero;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 30, message = "Máximo 30 caracteres")
    @Column(name = "nombre_servicio_parqueadero", nullable = false, length = 30)
    private String nombre;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_tipo_vehiculo")
    private TipoVehiculo tipoVehiculo;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 200, message = "Máximo 200 caracteres")
    @Column(name = "descripcion_servicio_parqueadero", nullable = false, length = 200)
    private String descripcion;

    @NotBlank(message = "Selecciona el tipo de cobro")
    @Size(max = 10)
    @Column(name = "tipo_cobro", nullable = false, length = 10)
    private String tipoCobro;

    @NotNull(message = "El costo es obligatorio")
    @PositiveOrZero(message = "El costo no puede ser negativo")
    @Column(name = "costo_servicio_parqueadero", nullable = false, columnDefinition = "numeric(12,2)")
    private Double costo;

    @Column(name = "estado_servicio_parqueadero")
    private Boolean estado = true;

    // true si está activo. Un estado NULL en la base también se toma como activo
    public boolean isActivo() {
        return !Boolean.FALSE.equals(estado);
    }

    // HORA -> "Por hora", DIA -> "Por día", MES -> "Por mes" (para mostrar en pantalla)
    public String getTipoCobroTexto() {
        if ("HORA".equals(tipoCobro)) return "Por hora";
        if ("DIA".equals(tipoCobro)) return "Por día";
        if ("MES".equals(tipoCobro)) return "Por mes";
        return tipoCobro == null ? "—" : tipoCobro;
    }
}
