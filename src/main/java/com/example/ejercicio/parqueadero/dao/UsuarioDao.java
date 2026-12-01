package com.example.ejercicio.parqueadero.dao;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.parqueadero.domain.Usuario;

/**
 * DAO de la tabla usuario (administradores, controladores y clientes).
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
public interface UsuarioDao extends CrudRepository<Usuario, Integer> {

    // El login se hace con el correo (columna correo_usuario)
    Optional<Usuario> findFirstByCorreoIgnoreCase(String correo);
}
