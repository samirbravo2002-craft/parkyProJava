package com.example.ejercicio.parqueadero.dao;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.parqueadero.domain.MetodoPago;

/**
 * DAO de la tabla metodo_pago (Efectivo, Tarjeta, Nequi...).
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
public interface MetodoPagoDao extends CrudRepository<MetodoPago, Integer> {

    List<MetodoPago> findAllByOrderByIdMetodoPagoAsc();
}
