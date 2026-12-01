package com.example.ejercicio.parqueadero.dao;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.example.ejercicio.parqueadero.domain.ComprobantePago;
import com.example.ejercicio.parqueadero.domain.Reserva;

/**
 * DAO de la tabla comprobante_pago.
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 */
public interface ComprobantePagoDao extends CrudRepository<ComprobantePago, Integer> {

    // El primer comprobante de una reserva (para saber con qué se pagó)
    Optional<ComprobantePago> findFirstByReservaIdReservaOrderByIdComprobantePagoAsc(Integer idReserva);

    // Comprobantes de varias reservas a la vez (para el historial)
    List<ComprobantePago> findByReservaIn(Collection<Reserva> reservas);
}
