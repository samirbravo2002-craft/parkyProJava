package com.example.ejercicio.parqueadero.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.parqueadero.domain.TipoVehiculo;

/**
 * DAO de la tabla tipo_vehiculo.
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
public interface TipoVehiculoDao extends CrudRepository<TipoVehiculo, Integer> {

    List<TipoVehiculo> findAllByOrderByIdTipoVehiculoAsc();

    // Para no crear dos tipos con el mismo nombre
    Optional<TipoVehiculo> findFirstByNombreIgnoreCase(String nombre);
}
