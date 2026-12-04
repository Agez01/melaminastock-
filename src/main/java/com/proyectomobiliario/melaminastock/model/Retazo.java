package com.proyectomobiliario.melaminastock.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/**
 * Modelo representativo de un retazo o merma aprovechable de tablero de melamina.
 */
@Entity
@Table(name = "retazo")
public class Retazo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "orden_trabajo_id")
    private OrdenTrabajo ordenTrabajo;

    @Convert(converter = MetrosAMilimetrosConverter.class)
    @Column(name = "largo_mm", nullable = false)
    private Double largo; // En metros (ej. 1.20 m)

    @Convert(converter = MetrosAMilimetrosConverter.class)
    @Column(name = "ancho_mm", nullable = false)
    private Double ancho; // En metros (ej. 0.80 m)

    @Column(name = "espesor_mm", nullable = false)
    private Double espesor = 18.0;

    @Column(name = "disponible", nullable = false)
    private boolean reutilizable;

    @Column(length = 100)
    private String ubicacion = "Almacén";

    public Retazo() {
    }

    public Retazo(Integer id, Material material, OrdenTrabajo ordenTrabajo, Double largo, Double ancho, boolean reutilizable) {
        this.id = id;
        this.material = material;
        this.ordenTrabajo = ordenTrabajo;
        this.largo = largo;
        this.ancho = ancho;
        this.reutilizable = reutilizable;
    }

    /**
     * Calcula el área del retazo en metros cuadrados (m²).
     * @return área calculada o 0.0 si las dimensiones no están definidas.
     */
    public double calcularArea() {
        if (this.largo == null || this.ancho == null) {
            return 0.0;
        }
        return Math.round((this.largo * this.ancho) * 1000.0) / 1000.0;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public OrdenTrabajo getOrdenTrabajo() {
        return ordenTrabajo;
    }

    public void setOrdenTrabajo(OrdenTrabajo ordenTrabajo) {
        this.ordenTrabajo = ordenTrabajo;
    }

    public Double getLargo() {
        return largo;
    }

    public void setLargo(Double largo) {
        this.largo = largo;
    }

    public Double getAncho() {
        return ancho;
    }

    public void setAncho(Double ancho) {
        this.ancho = ancho;
    }

    public boolean isReutilizable() {
        return reutilizable;
    }

    public void setReutilizable(boolean reutilizable) {
        this.reutilizable = reutilizable;
    }

    public Double getEspesor() {
        return espesor;
    }

    public void setEspesor(Double espesor) {
        this.espesor = espesor;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }
}
