package com.proyectomobiliario.melaminastock.interfaces;

import com.proyectomobiliario.melaminastock.model.Retazo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio de retazos (sobrantes de tableros) generados en las órdenes de trabajo.
 */
@Repository
public interface IRetazo extends JpaRepository<Retazo, Integer> {

    /** Todos los retazos con su tablero y su orden cargados en la misma consulta. */
    @Override
    @EntityGraph(attributePaths = {"material", "ordenTrabajo"})
    List<Retazo> findAll();

    /** Cantidad de retazos que todavía se pueden reutilizar (indicador del resumen). */
    int countByReutilizableTrue();
}
