package com.example.ejercicio.parqueadero.dao;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.parqueadero.domain.Vehiculo;

/**
 * DAO de la tabla vehiculo.
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
// La llave de vehiculo es la placa (String)
public interface VehiculoDao extends CrudRepository<Vehiculo, String> {

    List<Vehiculo> findAllByOrderByPlacaAsc();

    // Vehículos de un cliente (pantalla de detalle)
    List<Vehiculo> findByClienteNoDocumentoOrderByPlacaAsc(Integer noDocumento);

    boolean existsByClienteNoDocumento(Integer noDocumento);

    boolean existsByTipoVehiculoIdTipoVehiculo(Integer idTipoVehiculo);
}
