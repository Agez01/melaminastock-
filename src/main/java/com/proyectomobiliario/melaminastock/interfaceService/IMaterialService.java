package com.proyectomobiliario.melaminastock.interfaceService;

import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de servicio para Materiales.
 */
public interface IMaterialService {

    List<Material> listar();

    List<Material> listar(String filtroNombre);

    Optional<Material> listarId(int id);

    Optional<Material> buscarPorCodigo(String codigo);

    Material guardar(Material material);

    Material actualizarDatos(Material material);

    void eliminar(int id);

    List<Material> listarBajoStockMinimo();

    List<OrdenTrabajo> listarOrdenesTrabajo();

    Optional<OrdenTrabajo> buscarOrdenTrabajoPorId(int id);
}
