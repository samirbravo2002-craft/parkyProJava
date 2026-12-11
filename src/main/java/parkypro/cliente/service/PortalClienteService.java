package parkypro.cliente.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import parkypro.cliente.dto.ReservaClienteForm;
import parkypro.cliente.dto.VehiculoForm;
import parkypro.control.dao.ClienteDao;
import parkypro.control.dao.ComprobantePagoDao;
import parkypro.control.dao.MetodoPagoDao;
import parkypro.control.dao.ReservaDao;
import parkypro.control.dao.VehiculoDao;
import parkypro.control.domain.Cliente;
import parkypro.control.domain.ComprobantePago;
import parkypro.control.domain.Limpiador;
import parkypro.control.domain.MetodoPago;
import parkypro.control.domain.Reserva;
import parkypro.control.domain.ServicioLavado;
import parkypro.control.domain.ServicioParqueadero;
import parkypro.control.domain.TipoVehiculo;
import parkypro.control.domain.Vehiculo;
import parkypro.control.dto.ReservaForm;
import parkypro.control.service.ICatalogoService;
import parkypro.control.service.ILimpiadorService;
import parkypro.control.service.IReservaService;

/**
 * Reglas del módulo cliente: el cliente que inició sesión gestiona SUS vehículos y SUS reservas.
 *
 * Qué reutiliza del módulo control:
 *   - IReservaService.crear(...)  -> las reglas de cupos, precios y comprobante NO se duplican aquí.
 *   - ICatalogoService            -> tipos de vehículo y servicios.
 *   - Los DAO y domain            -> son las mismas tablas.
 * Qué agrega este servicio: comprobar SIEMPRE que la placa o la reserva pertenece al cliente.
 */
@Service
public class PortalClienteService implements IPortalClienteService {

    @Autowired
    private ClienteDao clienteDao;

    @Autowired
    private VehiculoDao vehiculoDao;

    @Autowired
    private ReservaDao reservaDao;

    @Autowired
    private ComprobantePagoDao comprobanteDao;

    @Autowired
    private MetodoPagoDao metodoPagoDao;

    @Autowired
    private ICatalogoService catalogoService;

    @Autowired
    private ILimpiadorService limpiadorService;

    @Autowired
    private IReservaService reservaService;

    @Override
    @Transactional(readOnly = true)
    public Cliente clienteActual(String correo) {
        return clienteDao.findFirstByUsuarioCorreoIgnoreCase(correo == null ? "" : correo.trim())
                .orElseThrow(() -> error("Tu usuario no está registrado como cliente. Acércate al parqueadero."));
    }

    // ===================== Vehículos =====================

    @Override
    @Transactional(readOnly = true)
    public List<Vehiculo> misVehiculos(String correo) {
        return vehiculoDao.findByClienteNoDocumentoOrderByPlacaAsc(clienteActual(correo).getNoDocumento());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehiculo> misVehiculosActivos(String correo) {
        return misVehiculos(correo).stream().filter(Vehiculo::isActivo).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Vehiculo miVehiculo(String correo, String placa) {
        Cliente cliente = clienteActual(correo);
        return vehiculoDao.findById(limpiarPlaca(placa))
                .filter(v -> esDe(v, cliente))
                .orElseThrow(() -> error("Ese vehículo no está registrado a tu nombre."));
    }

    @Override
    @Transactional
    public void agregarVehiculo(String correo, VehiculoForm f) {
        Cliente cliente = clienteActual(correo);

        String placa = limpiarPlaca(f.getPlaca());
        if (!placa.matches("^[A-Z0-9]{5,7}$")) {
            throw error("La placa debe tener entre 5 y 7 letras o números (ej. ABC123).");
        }
        TipoVehiculo tipo = tipoValido(f.getIdTipoVehiculo());

        Vehiculo v = vehiculoDao.findById(placa).orElse(null);
        if (v == null) {
            v = new Vehiculo();
            v.setPlaca(placa);
        } else if (esDe(v, cliente)) {
            throw error("La placa " + placa + " ya está en tu lista de vehículos.");
        } else if (v.getCliente() != null) {
            throw error("La placa " + placa + " está registrada por otro cliente. Acércate al parqueadero.");
        } else if (v.getTipoVehiculo() != null && !mismoTipo(v.getTipoVehiculo(), tipo)
                && reservaDao.existsByVehiculoPlaca(placa)) {
            // El vehículo ya vino al parqueadero sin cliente: se puede asociar, pero no cambiar su tipo
            throw error("La placa " + placa + " ya está registrada como " + v.getTipoVehiculo().getNombre() + ".");
        }

        v.setCliente(cliente);
        v.setTipoVehiculo(tipo);
        copiarDatos(f, v);
        v.setEstado(true);
        vehiculoDao.save(v);
    }

    @Override
    @Transactional
    public void editarVehiculo(String correo, VehiculoForm f) {
        Vehiculo v = miVehiculo(correo, f.getPlaca());
        TipoVehiculo tipo = tipoValido(f.getIdTipoVehiculo());

        // Con reservas, cambiar el tipo dejaría el historial inconsistente
        if (!mismoTipo(v.getTipoVehiculo(), tipo) && reservaDao.existsByVehiculoPlaca(v.getPlaca())) {
            throw error("No puedes cambiar el tipo de un vehículo que ya tiene reservas.");
        }
        v.setTipoVehiculo(tipo);
        copiarDatos(f, v);
        vehiculoDao.save(v);
    }

    @Override
    @Transactional
    public boolean eliminarVehiculo(String correo, String placa) {
        Vehiculo v = miVehiculo(correo, placa);
        if (reservaDao.existsByVehiculoPlacaAndEstado(v.getPlaca(), Reserva.ACTIVA)) {
            throw error("El vehículo " + v.getPlaca() + " está dentro del parqueadero. Espera a que salga.");
        }
        // Si tiene reservas no se borra (las reservas lo necesitan): solo se desactiva
        if (reservaDao.existsByVehiculoPlaca(v.getPlaca())) {
            v.setEstado(false);
            vehiculoDao.save(v);
            return false;
        }
        vehiculoDao.delete(v);
        return true;
    }

    @Override
    @Transactional
    public void activarVehiculo(String correo, String placa) {
        Vehiculo v = miVehiculo(correo, placa);
        v.setEstado(true);
        vehiculoDao.save(v);
    }

    // ===================== Reservas =====================

    @Override
    @Transactional(readOnly = true)
    public List<Reserva> misReservas(String correo) {
        List<Reserva> lista = reservaDao.findByClienteNoDocumentoOrderByIdReservaDesc(
                clienteActual(correo).getNoDocumento());
        if (lista.isEmpty()) return lista;

        // Nombre del método de pago de cada reserva (una sola consulta)
        Map<Integer, String> metodos = new HashMap<>();
        for (ComprobantePago c : comprobanteDao.findByReservaIn(lista)) {
            metodos.putIfAbsent(c.getReserva().getIdReserva(), c.getMetodoPago().getNombre());
        }
        lista.forEach(r -> r.setMetodoPago(metodos.getOrDefault(r.getIdReserva(), "—")));
        return lista;
    }

    @Override
    @Transactional(readOnly = true)
    public Reserva miReserva(String correo, Integer idReserva) {
        Cliente cliente = clienteActual(correo);
        Reserva r = reservaService.buscarPorId(idReserva);
        if (r == null || r.getCliente() == null
                || !Objects.equals(r.getCliente().getNoDocumento(), cliente.getNoDocumento())) {
            throw error("Esa reserva no existe o no es tuya.");
        }
        return r;
    }

    @Override
    @Transactional
    public Reserva crearReserva(String correo, ReservaClienteForm f) {
        if (f.getPlaca() == null || f.getPlaca().isBlank()) {
            throw error("Selecciona uno de tus vehículos.");
        }
        // 1) El vehículo debe ser del cliente, estar activo y tener tipo
        Vehiculo v = miVehiculo(correo, f.getPlaca());
        if (!v.isActivo()) {
            throw error("El vehículo " + v.getPlaca() + " está inactivo. Actívalo en Mis vehículos.");
        }
        if (v.getTipoVehiculo() == null) {
            throw error("El vehículo " + v.getPlaca() + " no tiene tipo. Edítalo en Mis vehículos.");
        }

        // 2) Se arma el ReservaForm del módulo control y se usan SUS reglas (cupos, precios, pago)
        ReservaForm rf = new ReservaForm();
        rf.setPlaca(v.getPlaca());
        rf.setIdTipoVehiculo(v.getTipoVehiculo().getIdTipoVehiculo());
        rf.setIdServicioParqueadero(f.getIdServicioParqueadero());
        rf.setIdMetodoPago(f.getIdMetodoPago());
        rf.setReferenciaPago(f.getReferenciaPago());

        // 3) Lavado: el cliente no elige limpiador, se asigna el primero activo
        if (f.getIdServicioLavado() != null) {
            rf.setIdServicioLavado(f.getIdServicioLavado());
            Limpiador limpiador = limpiadorService.listarLimpiadores().stream()
                    .filter(Limpiador::isActivo)
                    .findFirst()
                    .orElseThrow(() -> error("En este momento no hay limpiadores disponibles para el lavado."));
            rf.setIdLimpiador(limpiador.getIdLimpiador());
        }

        // 4) Efectivo: se paga en el parqueadero el valor exacto (ReservaService exige el monto)
        if (f.getIdMetodoPago() != null) {
            MetodoPago metodo = metodoPagoDao.findById(f.getIdMetodoPago()).orElse(null);
            if (metodo != null && metodo.isEfectivo()) {
                rf.setMontoRecibido(totalEstimado(f));
            }
        }

        return reservaService.crear(rf, correo);
    }

    // ===================== Ayudas =====================

    // Total según los precios de la base de datos (nunca del formulario)
    private BigDecimal totalEstimado(ReservaClienteForm f) {
        BigDecimal total = BigDecimal.ZERO;
        ServicioParqueadero parq = f.getIdServicioParqueadero() == null ? null
                : catalogoService.buscarServicioParqueadero(f.getIdServicioParqueadero());
        if (parq != null && parq.getCosto() != null) {
            total = total.add(BigDecimal.valueOf(parq.getCosto()));
        }
        ServicioLavado lav = f.getIdServicioLavado() == null ? null
                : catalogoService.buscarServicioLavado(f.getIdServicioLavado());
        if (lav != null && lav.getCosto() != null) {
            total = total.add(BigDecimal.valueOf(lav.getCosto()));
        }
        return total;
    }

    private TipoVehiculo tipoValido(Integer idTipo) {
        if (idTipo == null) {
            throw error("Selecciona el tipo de vehículo.");
        }
        TipoVehiculo tipo = catalogoService.buscarTipo(idTipo);
        if (tipo == null || !tipo.isActivo()) {
            throw error("El tipo de vehículo no existe o está inactivo.");
        }
        return tipo;
    }

    // Color, marca y modelo: opcionales, sin espacios de sobra y con el largo de la tabla
    private static void copiarDatos(VehiculoForm f, Vehiculo v) {
        v.setColor(recortar(f.getColor(), 11, "El color"));
        v.setMarca(recortar(f.getMarca(), 20, "La marca"));
        v.setModelo(recortar(f.getModelo(), 20, "El modelo"));
    }

    private static String recortar(String s, int max, String campo) {
        if (s == null || s.isBlank()) return null;
        String t = s.trim().replaceAll("\\s+", " ");
        if (t.length() > max) {
            throw error(campo + " puede tener máximo " + max + " caracteres.");
        }
        return t;
    }

    private static String limpiarPlaca(String placa) {
        return placa == null ? "" : placa.trim().toUpperCase().replaceAll("[^A-Z0-9]", "");
    }

    private static boolean esDe(Vehiculo v, Cliente c) {
        return v.getCliente() != null && Objects.equals(v.getCliente().getNoDocumento(), c.getNoDocumento());
    }

    private static boolean mismoTipo(TipoVehiculo a, TipoVehiculo b) {
        return a != null && b != null && Objects.equals(a.getIdTipoVehiculo(), b.getIdTipoVehiculo());
    }

    private static IllegalArgumentException error(String msg) {
        return new IllegalArgumentException(msg);
    }
}
