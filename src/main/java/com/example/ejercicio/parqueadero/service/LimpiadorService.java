package com.example.ejercicio.parqueadero.service;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ejercicio.parqueadero.dao.LimpiadorDao;
import com.example.ejercicio.parqueadero.dao.ReservaDao;
import com.example.ejercicio.parqueadero.domain.Limpiador;

/**
 * Implementación de ILimpiadorService: CRUD de la tabla limpiador.
 * El correo se guarda en minúsculas y no puede repetirse.
 */
@Service
public class LimpiadorService implements ILimpiadorService {

    @Autowired
    private LimpiadorDao limpiadorDao;

    @Autowired
    private ReservaDao reservaDao;

    @Override
    public List<Limpiador> listarLimpiadores() {
        return limpiadorDao.findAllByOrderByNombreAscApellidoAsc();
    }

    @Override
    public Limpiador buscarLimpiadorPorId(Integer id_limpiador) {
        return id_limpiador == null ? null : limpiadorDao.findById(id_limpiador).orElse(null);
    }

    @Override
    public void guardarLimpiador(Limpiador limpiador) {
        limpiador.setCorreo(limpiador.getCorreo().trim().toLowerCase());
        limpiadorDao.findFirstByCorreoIgnoreCase(limpiador.getCorreo()).ifPresent(otro -> {
            if (!Objects.equals(otro.getIdLimpiador(), limpiador.getIdLimpiador())) {
                throw new IllegalArgumentException("Ya hay un limpiador con ese correo.");
            }
        });
        limpiador.setNumeroDocumento(limpiador.getNumeroDocumento().trim());
        limpiadorDao.findFirstByTipoDocumentoAndNumeroDocumento(limpiador.getTipoDocumento(), limpiador.getNumeroDocumento())
                .ifPresent(otro -> {
                    if (!Objects.equals(otro.getIdLimpiador(), limpiador.getIdLimpiador())) {
                        throw new IllegalArgumentException("Ya hay un limpiador con ese documento.");
                    }
                });
        // Un checkbox sin marcar no se envía en el formulario: null significa "inactivo"
        if (limpiador.getEstado() == null) {
            limpiador.setEstado(false);
        }
        limpiadorDao.save(limpiador);
    }

    @Override
    @Transactional
    public boolean eliminarLimpiador(Integer id_limpiador) {
        Limpiador l = buscarLimpiadorPorId(id_limpiador);
        if (l == null) return true;
        if (reservaDao.existsByLimpiadorIdLimpiador(id_limpiador)) {
            // Tiene reservas (llave foránea en reserva.id_limpiador): borrarlo rompería
            // el historial, así que solo se desactiva
            l.setEstado(false);
            limpiadorDao.save(l);
            return false;
        }
        limpiadorDao.delete(l);
        return true;
    }
}
