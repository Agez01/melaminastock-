package com.proyectomobiliario.melaminastock.interfaces;

import com.proyectomobiliario.melaminastock.model.Movimiento;
import com.proyectomobiliario.melaminastock.model.TipoMovimiento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio de movimientos de inventario. Los movimientos son auditoría: solo se crean y se consultan.
 */
@Repository
public interface IMovimiento extends JpaRepository<Movimiento, Integer> {

    /**
     * Movimientos para el reporte. Cada filtro es opcional: si llega null, no se aplica.
     * "join fetch" trae el material y la orden en la misma consulta, para no hacer una por fila.
     *
     * @param desde      fecha y hora inicial (inclusive), o null
     * @param fin        fecha y hora final (exclusiva), o null
     * @param materialId material a filtrar, o null para todos
     * @param tipo       ENTRADA, SALIDA o null para ambos
     * @return movimientos del más reciente al más antiguo
     */
    @Query("""
        select m from Movimiento m join fetch m.material left join fetch m.ordenTrabajo
        where (:desde is null or m.fecha >= :desde) and (:fin is null or m.fecha < :fin)
          and (:materialId is null or m.material.id = :materialId)
          and (:tipo is null or m.tipo = :tipo)
        order by m.fecha desc, m.id desc
        """)
    List<Movimiento> filtrar(LocalDateTime desde, LocalDateTime fin, Integer materialId, TipoMovimiento tipo);

    /** Historial completo, del más reciente al más antiguo, con material y orden cargados de una vez. */
    @EntityGraph(attributePaths = {"material", "ordenTrabajo"})
    List<Movimiento> findAllByOrderByFechaDesc();
}
