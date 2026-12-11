package parkypro.control.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import parkypro.control.domain.Reserva;

/**
 * DAO de la tabla reserva.
 * Spring Data JPA crea la implementación sola: CrudRepository ya trae save, findById,
 * findAll, deleteById, existsById... y los métodos extra se arman con el NOMBRE
 * (findBy..., existsBy..., OrderBy...): Spring lee el nombre y genera la consulta SQL.
 * Las consultas con @Query están escritas en JPQL: usan los nombres de las CLASES y
 * atributos Java (Reserva, r.vehiculo...), no los de las tablas. :nombre = parámetro.
 */
public interface ReservaDao extends CrudRepository<Reserva, Integer> {

    List<Reserva> findAllByOrderByIdReservaDesc();

    // Búsqueda por placa (para el historial)
    List<Reserva> findByVehiculoPlacaContainingIgnoreCaseOrderByIdReservaDesc(String placa);

    // ¿Esa placa ya está dentro del parqueadero?
    boolean existsByVehiculoPlacaAndEstado(String placa, Short estado);

    // Los exists... se usan antes de eliminar, para no borrar algo que tiene reservas
    boolean existsByClienteNoDocumento(Integer noDocumento);

    // Reservas de un cliente, la más reciente primero (módulo cliente)
    List<Reserva> findByClienteNoDocumentoOrderByIdReservaDesc(Integer noDocumento);

    // ¿El vehículo tiene reservas? Si las tiene no se puede borrar, solo desactivar
    boolean existsByVehiculoPlaca(String placa);

    boolean existsByServicioParqueaderoIdServicioParqueadero(Integer id);

    boolean existsByServicioLavadoIdServicioLavado(Integer id);

    boolean existsByLimpiadorIdLimpiador(Integer idLimpiador);

    // Vehículos de un tipo que están ahora en el parqueadero (estado = 1)
    @Query("select count(r) from Reserva r where r.vehiculo.tipoVehiculo.idTipoVehiculo = :idTipo and r.estado = :estado")
    long contarPorTipoYEstado(@Param("idTipo") Integer idTipo, @Param("estado") Short estado);

    // Dinero de las reservas de un día (no cuenta las anuladas)
    @Query("select coalesce(sum(sp.costo + coalesce(sl.costo, 0.0)), 0.0) from Reserva r "
            + "join r.servicioParqueadero sp left join r.servicioLavado sl "
            + "where r.fecha = :fecha and r.estado <> :anulada")
    Double sumarIngresos(@Param("fecha") LocalDate fecha, @Param("anulada") Short anulada);

    // Reservas de un día (no cuenta las anuladas)
    @Query("select count(r) from Reserva r where r.fecha = :fecha and r.estado <> :anulada")
    long contarReservas(@Param("fecha") LocalDate fecha, @Param("anulada") Short anulada);
}
