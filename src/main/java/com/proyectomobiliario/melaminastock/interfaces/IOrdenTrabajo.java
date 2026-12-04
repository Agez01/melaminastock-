package com.proyectomobiliario.melaminastock.interfaces;

import com.proyectomobiliario.melaminastock.model.EstadoOrden;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de órdenes de trabajo. Spring Data genera las consultas a partir del nombre de cada método.
 */
@Repository
public interface IOrdenTrabajo extends JpaRepository<OrdenTrabajo, Integer> {
    Optional<OrdenTrabajo> findByCodigo(String codigo);

    /** Todas las órdenes ordenadas por código, para la pantalla de gestión. */
    List<OrdenTrabajo> findAllByOrderByCodigoAsc();

    /** Órdenes de un estado; llena los combos de salidas y retazos solo con las EN_PROCESO. */
    List<OrdenTrabajo> findByEstadoOrderByCodigoAsc(EstadoOrden estado);
}

