package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaces.IRetazo;
import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.Retazo;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Servicio para gestionar retazos persistidos en MySQL. */
@Service
@Transactional
public class RetazoService {

    private static final double MEDIDA_MINIMA_M = 0.05;
    private static final double MEDIDA_MAXIMA_M = 3.00;

    private final IRetazo retazoRepository;
    private final MaterialService materialService;

    public RetazoService(IRetazo retazoRepository, MaterialService materialService) {
        this.retazoRepository = retazoRepository;
        this.materialService = materialService;
    }

    /** Carga registros de demostración solo cuando no existen retazos guardados. */
    @PostConstruct
    public void cargarRetazosIniciales() {
        if (retazoRepository.count() > 0) return;

        Material tableroBlanco = materialService.buscarPorCodigo("TAB-BLA-18").orElse(null);
        Material tableroRoble = materialService.buscarPorCodigo("TAB-ROB-18").orElse(null);
        OrdenTrabajo orden1 = materialService.buscarOrdenPorCodigo("OT-2026-001").orElse(null);
        OrdenTrabajo orden2 = materialService.buscarOrdenPorCodigo("OT-2026-002").orElse(null);

        if (tableroBlanco != null && orden1 != null) {
            retazoRepository.save(new Retazo(null, tableroBlanco, orden1, 1.20, 0.80, true));
            retazoRepository.save(new Retazo(null, tableroBlanco, orden1, 0.45, 0.25, false));
        }
        if (tableroRoble != null && orden2 != null) {
            retazoRepository.save(new Retazo(null, tableroRoble, orden2, 0.90, 0.55, true));
        }
    }

    /**
     * Lista todos los retazos registrados, reutilizables y de desecho.
     *
     * @return retazos con su tablero y su orden
     */
    @Transactional(readOnly = true)
    public List<Retazo> listarTodos() {
        return retazoRepository.findAll();
    }

    /**
     * Lista solo los retazos que todavía se pueden reutilizar en otro corte.
     *
     * @return retazos reutilizables
     */
    @Transactional(readOnly = true)
    public List<Retazo> listarDisponibles() {
        return retazoRepository.findAll().stream().filter(Retazo::isReutilizable).toList();
    }

    /**
     * Cuenta los retazos reutilizables; se muestra como indicador en el resumen del almacén.
     *
     * @return cantidad de retazos reutilizables
     */
    @Transactional(readOnly = true)
    public int contarDisponibles() {
        return retazoRepository.countByReutilizableTrue();
    }

    /**
     * Registra un retazo validando tablero, orden y medidas.
     *
     * @return true si el retazo se guardó; false si los datos no son válidos.
     * @throws OrdenNoDisponibleException si la orden de origen no está EN_PROCESO
     */
    public boolean guardar(Integer materialId, Integer ordenTrabajoId,
                           Double largo, Double ancho, boolean reutilizable) {
        if (materialId == null || ordenTrabajoId == null || largo == null || ancho == null) {
            return false;
        }
        if (largo < MEDIDA_MINIMA_M || largo > MEDIDA_MAXIMA_M
                || ancho < MEDIDA_MINIMA_M || ancho > MEDIDA_MAXIMA_M) {
            return false;
        }

        Material material = materialService.buscar(materialId);
        OrdenTrabajo orden = materialService.buscarOrdenPorId(ordenTrabajoId);
        if (!esTablero(material) || orden == null) {
            return false;
        }
        // Un retazo sale del corte de una orden en fabricación, no de una pendiente o terminada
        if (!orden.estaEnProceso()) {
            throw new OrdenNoDisponibleException("La orden " + orden.getCodigo() + " está "
                    + orden.getEstado().getEtiqueta().toLowerCase()
                    + ": solo se registran retazos de órdenes en proceso.");
        }

        retazoRepository.save(new Retazo(null, material, orden, largo, ancho, reutilizable));
        return true;
    }

    /**
     * Elimina un retazo existente.
     *
     * @return true si se eliminó; false si el identificador no existe.
     */
    public boolean eliminar(Integer id) {
        if (id == null || !retazoRepository.existsById(id)) {
            return false;
        }
        retazoRepository.deleteById(id);
        return true;
    }

    private boolean esTablero(Material material) {
        if (material == null) {
            return false;
        }
        return "plancha".equalsIgnoreCase(material.getUnidadMedida())
                || (material.getNombre() != null
                && material.getNombre().toLowerCase().contains("tablero"));
    }
}
