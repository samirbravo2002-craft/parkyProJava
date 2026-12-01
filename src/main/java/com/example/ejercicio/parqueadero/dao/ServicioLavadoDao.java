package com.example.ejercicio.parqueadero.dao;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.parqueadero.domain.ServicioLavado;

/**
 * DAO de la tabla servicio_lavado.
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
public interface ServicioLavadoDao extends CrudRepository<ServicioLavado, Integer> {

    List<ServicioLavado> findAllByOrderByTipoVehiculoIdTipoVehiculoAscCostoAsc();

    // ¿Algún servicio usa este tipo de vehículo? (antes de eliminar el tipo)
    boolean existsByTipoVehiculoIdTipoVehiculo(Integer idTipoVehiculo);
}
