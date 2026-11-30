package com.example.ejercicio.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.domain.Limpiador;

/**
 * DAO de la tabla limpiador.
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
public interface LimpiadorDao extends CrudRepository<Limpiador, Integer> {

    List<Limpiador> findAllByOrderByNombreAscApellidoAsc();

    // Para no repetir correos (sin importar mayúsculas)
    Optional<Limpiador> findFirstByCorreoIgnoreCase(String correo);
}
