package com.example.ejercicio.parqueadero.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * ENTIDAD Reserva: tabla "reserva".
 * estado_reserva: 1 = en el parqueadero (ocupa cupo), 2 = finalizada (ya salió), 0 = anulada.
 * hora_salida queda vacía hasta que se registra la salida.
 * El total se calcula con los costos de los servicios (la tabla no guarda el total).
 * @Data (Lombok) genera getters, setters, equals, hashCode y toString al compilar.
 */
@Data
@Entity
@Table(name = "reserva")
public class Reserva {

    // Valores posibles de estado_reserva
    public static final short ANULADA = 0;
    public static final short ACTIVA = 1;
    public static final short FINALIZADA = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Integer idReserva;

    // Opcional: las reservas de personas no registradas no tienen cliente
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "no_documento_cliente")
    private Cliente cliente;

    @NotNull(message = "Selecciona el vehículo")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "placa_vehiculo", nullable = false)
    private Vehiculo vehiculo;

    // Usuario (administrador o controlador) que hizo la reserva
    @NotNull(message = "Falta el usuario que registra")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_usuario_registra", nullable = false)
    private Usuario usuarioRegistra;

    @NotNull(message = "La fecha es obligatoria")
    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @NotNull(message = "La hora de entrada es obligatoria")
    @Column(name = "hora_entrada", nullable = false)
    private LocalTime horaEntrada;

    @Column(name = "hora_salida")
    private LocalTime horaSalida;

    @NotNull(message = "Selecciona el servicio de parqueadero")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_servicio_parqueadero", nullable = false)
    private ServicioParqueadero servicioParqueadero;

    // Opcional: solo si el vehículo pidió lavado
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_servicio_lavado")
    private ServicioLavado servicioLavado;

    // Limpiador que hace el lavado. Solo se llena si la reserva incluye lavado
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_limpiador")
    private Limpiador limpiador;

    @NotNull(message = "El estado es obligatorio")
    @Column(name = "estado_reserva", nullable = false)
    private Short estado = ACTIVA;

    // No es columna: lo llena ReservaService desde comprobante_pago para mostrarlo
    @Transient
    private String metodoPago;

    // ---------- Valores calculados (no son columnas) ----------

    // Ejemplo: VCH-20261127-00012
    public String getCodigoVoucher() {
        if (idReserva == null) return "";
        String dia = fecha == null ? "00000000" : fecha.format(DateTimeFormatter.BASIC_ISO_DATE);
        return "VCH-" + dia + "-" + String.format("%05d", idReserva);
    }

    // Precios tomados de los servicios elegidos (0 si no hay servicio)
    // Nombre para historial y voucher: "No registrado" si la reserva no tiene cliente
    public String getNombreCliente() {
        return cliente == null ? "No registrado" : cliente.getNombreCompleto();
    }

    public BigDecimal getValorParqueadero() {
        return servicioParqueadero == null || servicioParqueadero.getCosto() == null
                ? BigDecimal.ZERO : BigDecimal.valueOf(servicioParqueadero.getCosto());
    }

    public BigDecimal getValorLavado() {
        return servicioLavado == null || servicioLavado.getCosto() == null
                ? BigDecimal.ZERO : BigDecimal.valueOf(servicioLavado.getCosto());
    }

    public BigDecimal getTotal() {
        return getValorParqueadero().add(getValorLavado());
    }

    public TipoVehiculo getTipoVehiculo() {
        return vehiculo == null ? null : vehiculo.getTipoVehiculo();
    }

    public boolean isActiva() {
        return estado != null && estado == ACTIVA;
    }

    // Texto que se muestra en el historial y en el voucher
    public String getEstadoTexto() {
        if (estado == null) return "—";
        if (estado == ACTIVA) return "En parqueadero";
        if (estado == FINALIZADA) return "Finalizada";
        if (estado == ANULADA) return "Anulada";
        return "Estado " + estado;
    }
}
