package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaceService.IMaterialService;
import com.proyectomobiliario.melaminastock.interfaces.IMaterial;
import com.proyectomobiliario.melaminastock.interfaces.IOrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.EstadoOrden;
import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicio de negocio para la gestión de materiales.
 *
 * <p>El stock de un material existente solo se modifica mediante movimientos de
 * entrada/salida. El formulario de edición actualiza los datos descriptivos y el
 * stock mínimo, pero no el stock actual.</p>
 */
@Service
@Transactional
public class MaterialService implements IMaterialService {

    private final IMaterial materialRepository;
    private final IOrdenTrabajo ordenTrabajoRepository;

    public MaterialService(IMaterial materialRepository, IOrdenTrabajo ordenTrabajoRepository) {
        this.materialRepository = materialRepository;
        this.ordenTrabajoRepository = ordenTrabajoRepository;
    }

    /**
     * Carga de datos iniciales en MySQL si la base de datos está vacía.
     */
    @PostConstruct
    public void inicializarDatosSiEsNecesario() {
        if (materialRepository.count() == 0) {
            materialRepository.save(new Material(null, "TAB-BLA-18", "Tablero Melamina Blanco 18mm (2.14 x 2.44 m)", TipoMaterial.MATERIA_PRIMA, "plancha", 15, 5));
            materialRepository.save(new Material(null, "TAB-ROB-18", "Tablero Melamina Roble Santana 18mm (2.15 x 2.44 m)", TipoMaterial.MATERIA_PRIMA, "plancha", 3, 5));
            materialRepository.save(new Material(null, "TAP-BLA-22", "Tapacanto Delgado Blanco 22mm x 0.45mm", TipoMaterial.MATERIA_PRIMA, "metro", 180, 50));
            materialRepository.save(new Material(null, "HER-BIS-35", "Bisagra Cangrejo Cierre Lento 35mm", TipoMaterial.MATERIA_PRIMA, "par", 45, 20));
            materialRepository.save(new Material(null, "HER-COR-45", "Corredera Telescópica Pesada 45cm Zincada", TipoMaterial.MATERIA_PRIMA, "par", 6, 10));
            materialRepository.save(new Material(null, "FIJ-TOR-50", "Tornillo Spax Autorroscante 4x50mm (x500)", TipoMaterial.MATERIA_PRIMA, "caja", 12, 5));
            materialRepository.save(new Material(null, "MUE-CLO-01", "Clóset 3 Puertas y 2 Cajones Roble", TipoMaterial.PRODUCTO_TERMINADO, "unidad", 2, 1));
            materialRepository.save(new Material(null, "MUE-ESC-01", "Escritorio Juvenil con Cajonera Blanco", TipoMaterial.PRODUCTO_TERMINADO, "unidad", 1, 2));
        }

        if (ordenTrabajoRepository.count() == 0) {
            // Las órdenes de demostración nacen EN_PROCESO para que se puedan registrar salidas y retazos
            ordenTrabajoRepository.save(ordenDemo("OT-2026-001", "Inmobiliaria Los Sauces SAC"));
            ordenTrabajoRepository.save(ordenDemo("OT-2026-002", "Juan Carlos Pérez"));
            ordenTrabajoRepository.save(ordenDemo("OT-2026-003", "Condominio Vista Verde"));
        }
    }

    private OrdenTrabajo ordenDemo(String codigo, String cliente) {
        OrdenTrabajo orden = new OrdenTrabajo(null, codigo, cliente, EstadoOrden.EN_PROCESO);
        orden.setFechaInicio(LocalDate.now());
        return orden;
    }

    /**
     * Lista los materiales activos del catálogo (los dados de baja lógica no aparecen).
     *
     * @return materiales activos
     */
    @Override
    @Transactional(readOnly = true)
    public List<Material> listar() {
        return materialRepository.findByActivoTrue();
    }

    /**
     * Igual que {@link #listar()}; se conserva porque lo usan los controladores de movimientos y mermas.
     *
     * @return materiales activos
     */
    public List<Material> listarTodos() {
        return listar();
    }

    /**
     * Lista el catálogo activo; si se escribe un texto, filtra por nombre o por código.
     *
     * @param q texto del buscador (puede venir vacío)
     * @return materiales activos que coinciden
     */
    @Override
    @Transactional(readOnly = true)
    public List<Material> listar(String q) {
        if (q == null || q.trim().isEmpty()) {
            return materialRepository.findByActivoTrue();
        }
        return materialRepository.buscarActivosPorNombreOCodigo(q.trim());
    }

    /**
     * Busca un material por su identificador, incluso si está dado de baja (para el historial).
     *
     * @param id identificador del material
     * @return el material, o vacío si no existe
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Material> listarId(int id) {
        return materialRepository.findById(id);
    }

    /**
     * Busca un material por su código único; se usa para validar códigos repetidos.
     *
     * @param codigo código del material, por ejemplo TAB-BLA-18
     * @return el material, o vacío si no existe
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<Material> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        return materialRepository.findByCodigo(codigo.trim());
    }

    /**
     * Busca un material activo y bloquea su fila (SELECT … FOR UPDATE) hasta que termine la transacción.
     * Así dos movimientos simultáneos sobre el mismo material no pueden dejar el stock inconsistente.
     *
     * @param id identificador del material
     * @return el material activo, o null si no existe o está dado de baja
     */
    @Transactional
    public Material buscar(Integer id) {
        if (id == null) return null;
        return materialRepository.bloquearActivo(id).orElse(null);
    }

    /**
     * Guarda un material nuevo o actualiza el stock como parte de un movimiento.
     * No se usa directamente desde el formulario de edición.
     */
    @Override
    public Material guardar(Material material) {
        normalizar(material);
        return materialRepository.save(material);
    }

    /**
     * Actualiza los datos descriptivos de un material existente sin tocar el stock.
     * El stock actual se modifica únicamente desde el módulo de movimientos.
     */
    @Override
    public Material actualizarDatos(Material formulario) {
        if (formulario == null || formulario.getId() == null) {
            return null;
        }

        Material actual = materialRepository.bloquearActivo(formulario.getId()).orElse(null);
        if (actual == null) {
            return null;
        }

        actual.setCodigo(limpiar(formulario.getCodigo()));
        actual.setNombre(limpiar(formulario.getNombre()));
        actual.setTipo(formulario.getTipo());
        actual.setUnidadMedida(limpiar(formulario.getUnidadMedida()));
        actual.setStockMinimo(formulario.getStockMinimo());

        return materialRepository.save(actual);
    }

    /**
     * Elimina un material. Si tiene movimientos o retazos se hace baja lógica (activo = false)
     * para conservar el historial; si no tiene ninguna referencia se borra de la base.
     *
     * @param id identificador del material
     */
    @Override
    public void eliminar(int id) {
        var material = materialRepository.bloquearActivo(id);
        if (material.isEmpty()) return;
        if (materialRepository.contarMovimientos(id) > 0 || materialRepository.contarRetazos(id) > 0) {
            material.get().retirar();
        } else {
            materialRepository.delete(material.get());
        }
    }

    /**
     * Materiales en alerta: activos con stockActual menor o igual a su stockMinimo.
     *
     * @return materiales bajo el mínimo, del menor al mayor stock
     */
    @Override
    @Transactional(readOnly = true)
    public List<Material> listarBajoStockMinimo() {
        return materialRepository.findBajoMinimo();
    }

    /**
     * Igual que {@link #listarBajoStockMinimo()}; se conserva porque lo usan otras clases.
     *
     * @return materiales bajo el mínimo
     */
    public List<Material> listarBajoMinimo() {
        return listarBajoStockMinimo();
    }

    /**
     * Lista todas las órdenes de trabajo, en cualquier estado.
     *
     * @return órdenes registradas
     */
    @Override
    @Transactional(readOnly = true)
    public List<OrdenTrabajo> listarOrdenesTrabajo() {
        return ordenTrabajoRepository.findAll();
    }

    /**
     * Igual que {@link #listarOrdenesTrabajo()}; se conserva porque lo usan otras clases.
     *
     * @return órdenes registradas
     */
    public List<OrdenTrabajo> listarOrdenes() {
        return listarOrdenesTrabajo();
    }

    /**
     * Lista solo las órdenes EN_PROCESO. Llena los combos de salidas y retazos,
     * porque solo una orden en fabricación puede recibir material o generar retazos.
     *
     * @return órdenes en proceso ordenadas por código
     */
    @Transactional(readOnly = true)
    public List<OrdenTrabajo> listarOrdenesEnProceso() {
        return ordenTrabajoRepository.findByEstadoOrderByCodigoAsc(EstadoOrden.EN_PROCESO);
    }

    /**
     * Busca una orden de trabajo por su identificador.
     *
     * @param id identificador de la orden
     * @return la orden, o vacío si no existe
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<OrdenTrabajo> buscarOrdenTrabajoPorId(int id) {
        return ordenTrabajoRepository.findById(id);
    }

    /**
     * Busca una orden por su código (por ejemplo OT-2026-001); lo usan los datos de demostración.
     *
     * @param codigo código de la orden
     * @return la orden, o vacío si no existe
     */
    @Transactional(readOnly = true)
    public Optional<OrdenTrabajo> buscarOrdenPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return Optional.empty();
        }
        return ordenTrabajoRepository.findByCodigo(codigo.trim());
    }

    /**
     * Busca una orden de trabajo por su identificador para registrar salidas y retazos.
     *
     * @param id identificador de la orden (puede ser null)
     * @return la orden, o null si no existe
     */
    public OrdenTrabajo buscarOrdenPorId(Integer id) {
        if (id == null) return null;
        return ordenTrabajoRepository.findById(id).orElse(null);
    }

    private void normalizar(Material material) {
        if (material == null) return;
        material.setCodigo(limpiar(material.getCodigo()));
        material.setNombre(limpiar(material.getNombre()));
        material.setUnidadMedida(limpiar(material.getUnidadMedida()));
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
