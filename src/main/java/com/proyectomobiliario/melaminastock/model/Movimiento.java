package com.proyectomobiliario.melaminastock.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * Modelo representativo de un movimiento de inventario (Entrada o Salida).
 */
@Entity
@Table(name = "movimiento")
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoMovimiento tipo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(nullable = false)
    private Integer cantidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "orden_trabajo_id")
    private OrdenTrabajo ordenTrabajo; // Opcional (obligatorio para salidas)

    @Column(nullable = false)
    private LocalDateTime fecha;

    /** Usuario que registró el movimiento (auditoría). Es null en los registros anteriores a este campo. */
    @Column(length = 50)
    private String usuario;

    /** Comentario opcional: proveedor o guía en una entrada, detalle de uso en una salida. */
    @Column(length = 255)
    private String observacion;

    public Movimiento() {
        this.fecha = LocalDateTime.now();
    }

    public Movimiento(Integer id, TipoMovimiento tipo, Material material, Integer cantidad, OrdenTrabajo ordenTrabajo, LocalDateTime fecha) {
        this.id = id;
        this.tipo = tipo;
        this.material = material;
        this.cantidad = cantidad;
        this.ordenTrabajo = ordenTrabajo;
        this.fecha = (fecha != null) ? fecha : LocalDateTime.now();
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public TipoMovimiento getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimiento tipo) {
        this.tipo = tipo;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public OrdenTrabajo getOrdenTrabajo() {
        return ordenTrabajo;
    }

    public void setOrdenTrabajo(OrdenTrabajo ordenTrabajo) {
        this.ordenTrabajo = ordenTrabajo;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}
