package parkypro.control.service;

import parkypro.control.dto.DashboardResumen;

/**
 * Contrato del servicio del dashboard (lo implementa DashboardService).
 */
public interface IDashboardService {

    // Cupos por tipo de vehículo, ingresos y número de reservas de hoy
    DashboardResumen obtener();
}
