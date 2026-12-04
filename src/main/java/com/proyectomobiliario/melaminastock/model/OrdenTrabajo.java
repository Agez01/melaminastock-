package com.proyectomobiliario.melaminastock.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Entidad JPA representativa de una Orden de Trabajo.
 * Una orden nace PENDIENTE; mientras está EN_PROCESO acepta salidas de material
 * y retazos, y al cerrarse pasa a TERMINADA.
 */
@Entity
@Table(name = "orden_trabajo")
public class OrdenTrabajo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El código de la OT es obligatorio")
    @Column(nullable = false, unique = true, length = 50)
    private String codigo;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Column(nullable = false, length = 150)
    private String cliente;

    @Size(max = 255, message = "La descripción admite hasta 255 caracteres")
    @Column(length = 255)
    private String descripcion;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "fecha_inicio")
    private LocalDate fechaInicio;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoOrden estado = EstadoOrden.PENDIENTE;

    public OrdenTrabajo() {
    }

    public OrdenTrabajo(Integer id, String codigo, String cliente) {
        this.id = id;
        this.codigo = codigo;
        this.cliente = cliente;
    }

    /**
     * Crea una orden indicando también su estado (lo usan los datos de demostración y las pruebas).
     *
     * @param id      identificador, o null para una orden nueva
     * @param codigo  código único de la orden, por ejemplo OT-2026-001
     * @param cliente nombre del cliente
     * @param estado  estado inicial de la orden
     */
    public OrdenTrabajo(Integer id, String codigo, String cliente, EstadoOrden estado) {
        this(id, codigo, cliente);
        this.estado = estado;
    }

    /**
     * Cierra la orden: pasa a TERMINADA y desde ese momento ya no acepta salidas ni retazos.
     */
    public void cerrar() {
        this.estado = EstadoOrden.TERMINADA;
    }

    /**
     * Indica si la orden está en fabricación y, por lo tanto, puede recibir salidas y retazos.
     *
     * @return true si el estado es EN_PROCESO
     */
    public boolean estaEnProceso() {
        return estado == EstadoOrden.EN_PROCESO;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getCliente() {
        return cliente;
    }

    public void setCliente(String cliente) {
        this.cliente = cliente;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        this.estado = estado;
    }
}
