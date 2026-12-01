package com.example.ejercicio.parqueadero.dao;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.parqueadero.domain.Cliente;

/**
 * DAO de la tabla cliente.
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
// La llave de cliente es el número de documento (Integer)
public interface ClienteDao extends CrudRepository<Cliente, Integer> {

    // Todos los clientes ordenados por usuario.nombre y luego usuario.apellido
    List<Cliente> findAllByOrderByUsuarioNombreAscUsuarioApellidoAsc();
}
