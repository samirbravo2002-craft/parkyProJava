package com.example.ejercicio.parqueadero.dao;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.parqueadero.domain.Rol;

/**
 * DAO de la tabla rol. No necesita métodos extra: ClienteService usa findAll()
 * para encontrar el rol CLIENTE.
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
public interface RolDao extends CrudRepository<Rol, Integer> {
}
