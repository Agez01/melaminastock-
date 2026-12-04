package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaces.IOrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio para la gestión de órdenes de trabajo (CU de órdenes).
 * Registra, edita y cierra órdenes; el estado decide si una orden acepta salidas y retazos.
 */
@Service
@Transactional
public class OrdenTrabajoService {

    private final IOrdenTrabajo ordenTrabajoRepository;

    public OrdenTrabajoService(IOrdenTrabajo ordenTrabajoRepository) {
        this.ordenTrabajoRepository = ordenTrabajoRepository;
    }

    /**
     * Lista todas las órdenes ordenadas por código para la pantalla de gestión.
     *
     * @return órdenes registradas
     */
    @Transactional(readOnly = true)
    public List<OrdenTrabajo> listar() {
        return ordenTrabajoRepository.findAllByOrderByCodigoAsc();
    }

    /**
     * Busca una orden por su identificador.
     *
     * @param id identificador de la orden
     * @return la orden, o vacío si no existe
     */
    @Transactional(readOnly = true)
    public Optional<OrdenTrabajo> buscar(Integer id) {
        if (id == null) return Optional.empty();
        return ordenTrabajoRepository.findById(id);
    }

    /**
     * Comprueba que ninguna otra orden use el mismo código (el código es único).
     *
     * @param codigo código a comprobar
     * @param id     identificador de la orden que se edita, o null si es nueva
     * @return true si el código está libre para esta orden
     */
    @Transactional(readOnly = true)
    public boolean codigoDisponible(String codigo, Integer id) {
        if (codigo == null) return true;
        return ordenTrabajoRepository.findByCodigo(codigo.trim())
                .map(existente -> existente.getId().equals(id))
                .orElse(true);
    }

    /**
     * Registra una orden nueva o actualiza los datos de una existente.
     * Al editar se copian solo los campos del formulario sobre la orden guardada.
     *
     * @param formulario datos enviados desde el modal
     * @return la orden guardada, o null si se intenta editar una orden que ya no existe
     */
    public OrdenTrabajo guardar(OrdenTrabajo formulario) {
        OrdenTrabajo orden = formulario.getId() == null
                ? new OrdenTrabajo()
                : ordenTrabajoRepository.findById(formulario.getId()).orElse(null);
        if (orden == null) return null;

        orden.setCodigo(limpiar(formulario.getCodigo()));
        orden.setCliente(limpiar(formulario.getCliente()));
        orden.setDescripcion(limpiar(formulario.getDescripcion()));
        orden.setFechaInicio(formulario.getFechaInicio());
        orden.setEstado(formulario.getEstado());
        return ordenTrabajoRepository.save(orden);
    }

    /**
     * Cierra una orden (pasa a TERMINADA): desde ese momento ya no acepta salidas ni retazos.
     *
     * @param id identificador de la orden
     * @return true si se cerró; false si no existe
     */
    public boolean cerrar(Integer id) {
        Optional<OrdenTrabajo> orden = buscar(id);
        if (orden.isEmpty()) return false;
        orden.get().cerrar();
        ordenTrabajoRepository.save(orden.get());
        return true;
    }

    private String limpiar(String texto) {
        if (texto == null) return null;
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
