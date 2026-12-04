package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaces.IMovimiento;
import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.Movimiento;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.TipoMovimiento;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Servicio transaccional para registrar y consultar movimientos persistidos en MySQL. */
@Service
@Transactional
public class MovimientoService {

    private static final Logger log = LoggerFactory.getLogger(MovimientoService.class);
    private static final int LARGO_MAXIMO_OBSERVACION = 255;

    private final IMovimiento movimientoRepository;
    private final MaterialService materialService;

    public MovimientoService(IMovimiento movimientoRepository, MaterialService materialService) {
        this.movimientoRepository = movimientoRepository;
        this.materialService = materialService;
    }

    /**
     * Carga los movimientos de demostración una sola vez, si la tabla está vacía.
     * Los movimientos se registran con la misma lógica de negocio que usa la
     * interfaz para que el historial y las existencias queden cuadrados.
     */
    @PostConstruct
    public void cargarMovimientosIniciales() {
        if (movimientoRepository.count() > 0) return;

        Material tablero = materialService.buscarPorCodigo("TAB-BLA-18").orElse(null);
        Material tapacanto = materialService.buscarPorCodigo("TAP-BLA-22").orElse(null);
        OrdenTrabajo orden = materialService.buscarOrdenPorCodigo("OT-2026-001").orElse(null);

        try {
            if (tablero != null) {
                registrarEntrada(tablero.getId(), 20);
            }
            if (tablero != null && orden != null) {
                registrarSalida(tablero.getId(), 5, orden.getId());
            }
            if (tapacanto != null && orden != null) {
                registrarSalida(tapacanto.getId(), 20, orden.getId());
            }
        } catch (StockInsuficienteException e) {
            log.warn("No se pudieron cargar todos los movimientos de demostración: {}", e.getMessage());
        }
    }

    /**
     * Historial completo de movimientos, del más reciente al más antiguo.
     *
     * @return movimientos con su material y su orden
     */
    @Transactional(readOnly = true)
    public List<Movimiento> listarTodos() {
        return movimientoRepository.findAllByOrderByFechaDesc();
    }

    /** Guarda la actualización del stock y el movimiento en una misma transacción. */
    public boolean registrarEntrada(Integer materialId, Integer cantidad) {
        return registrarEntrada(materialId, cantidad, null, null);
    }

    /**
     * Registra una entrada indicando quién la hizo y una observación opcional (proveedor, guía).
     * El aumento de stock y el movimiento se guardan en la misma transacción.
     *
     * @param materialId  material que ingresa
     * @param cantidad    cantidad mayor que cero
     * @param usuario     usuario que inició sesión (responsable)
     * @param observacion comentario opcional de hasta 255 caracteres
     * @return true si se registró; false si los datos no son válidos
     */
    public boolean registrarEntrada(Integer materialId, Integer cantidad, String usuario, String observacion) {
        if (materialId == null || cantidad == null || cantidad <= 0 || observacionMuyLarga(observacion)) return false;
        Material material = materialService.buscar(materialId);
        if (material == null) return false;

        material.setStockActual(material.getStockActual() + cantidad);
        materialService.guardar(material);
        movimientoRepository.save(nuevoMovimiento(TipoMovimiento.ENTRADA, material, cantidad, null, usuario, observacion));
        return true;
    }

    /**
     * Registra una salida, reduce el stock y la asocia a una orden de trabajo.
     * Lanza StockInsuficienteException cuando no hay unidades suficientes y
     * OrdenNoDisponibleException cuando la orden no está EN_PROCESO.
     */
    public Material registrarSalida(Integer materialId, Integer cantidad, Integer ordenTrabajoId) {
        return registrarSalida(materialId, cantidad, ordenTrabajoId, null, null);
    }

    /**
     * Registra una salida indicando quién la hizo y una observación opcional.
     * Aplica las mismas reglas que la salida sin responsable: stock suficiente y orden EN_PROCESO.
     *
     * @param materialId     material que sale
     * @param cantidad       cantidad mayor que cero
     * @param ordenTrabajoId orden de trabajo a la que se carga la salida
     * @param usuario        usuario que inició sesión (responsable)
     * @param observacion    comentario opcional de hasta 255 caracteres
     * @return el material con el stock actualizado, o null si los datos no son válidos
     */
    public Material registrarSalida(Integer materialId, Integer cantidad, Integer ordenTrabajoId,
                                    String usuario, String observacion) {
        if (materialId == null || cantidad == null || cantidad <= 0 || ordenTrabajoId == null
                || observacionMuyLarga(observacion)) return null;
        Material material = materialService.buscar(materialId);
        if (material == null) return null;

        if (cantidad > material.getStockActual()) {
            throw new StockInsuficienteException("Stock insuficiente para " + material.getNombre()
                    + ". Stock actual: " + material.getStockActual() + " " + material.getUnidadMedida()
                    + ", requerido: " + cantidad + " " + material.getUnidadMedida() + ".");
        }

        OrdenTrabajo ordenTrabajo = materialService.buscarOrdenPorId(ordenTrabajoId);
        if (ordenTrabajo == null) return null;
        // Solo una orden en fabricación puede recibir material; se valida antes de tocar el stock
        if (!ordenTrabajo.estaEnProceso()) {
            throw new OrdenNoDisponibleException("La orden " + ordenTrabajo.getCodigo() + " está "
                    + ordenTrabajo.getEstado().getEtiqueta().toLowerCase()
                    + ": solo se registran salidas para órdenes en proceso.");
        }

        material.setStockActual(material.getStockActual() - cantidad);
        materialService.guardar(material);
        movimientoRepository.save(nuevoMovimiento(TipoMovimiento.SALIDA, material, cantidad, ordenTrabajo, usuario, observacion));
        return material;
    }

    private Movimiento nuevoMovimiento(TipoMovimiento tipo, Material material, Integer cantidad,
                                       OrdenTrabajo orden, String usuario, String observacion) {
        Movimiento movimiento = new Movimiento(null, tipo, material, cantidad, orden, LocalDateTime.now());
        movimiento.setUsuario(limpiar(usuario));
        movimiento.setObservacion(limpiar(observacion));
        return movimiento;
    }

    private boolean observacionMuyLarga(String observacion) {
        return observacion != null && observacion.trim().length() > LARGO_MAXIMO_OBSERVACION;
    }

    private String limpiar(String texto) {
        if (texto == null || texto.isBlank()) return null;
        return texto.trim();
    }
}
