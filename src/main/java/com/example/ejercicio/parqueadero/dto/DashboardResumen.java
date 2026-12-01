package com.example.ejercicio.parqueadero.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Lo que muestra el dashboard fijo de arriba: cupos por tipo de vehículo,
 * totales y dinero ingresado hoy.
 * Lo arma DashboardService.obtener() y lo pinta el fragmento "dashboard" de layout.html.
 * @AllArgsConstructor (Lombok) crea el constructor con todos los campos en este orden.
 */
@Data
@AllArgsConstructor
public class DashboardResumen {

    private List<CupoTipo> tipos;
    private int totalCapacidad;
    private int totalOcupados;
    private int totalDisponibles;
    private BigDecimal ingresosHoy;
    private long reservasHoy;

    // Un cuadro del dashboard: cupos de un tipo de vehículo. porcentaje = ocupados * 100 / capacidad
    @Data
    @AllArgsConstructor
    public static class CupoTipo {
        private String nombre;
        private int capacidad;
        private int ocupados;
        private int disponibles;
        private int porcentaje;
    }
}
