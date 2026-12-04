package com.proyectomobiliario.melaminastock.controller;

import com.proyectomobiliario.melaminastock.interfaces.IMaterial;
import com.proyectomobiliario.melaminastock.interfaces.IMovimiento;
import com.proyectomobiliario.melaminastock.model.Movimiento;
import com.proyectomobiliario.melaminastock.model.TipoMovimiento;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador del reporte de movimientos (solo ADMIN). Filtra por rango de fechas, material y tipo,
 * y calcula los totales de entradas y salidas agrupados por unidad de medida.
 */
@Controller
public class ReporteController {
    private final IMovimiento movimientos;
    private final IMaterial materiales;

    public ReporteController(IMovimiento movimientos, IMaterial materiales) {
        this.movimientos = movimientos;
        this.materiales = materiales;
    }

    /**
     * Muestra el reporte con los filtros recibidos. Si la fecha inicial es posterior a la final,
     * no consulta y muestra un mensaje de error. Los totales se agrupan por unidad
     * porque no se pueden sumar planchas con metros.
     */
    @GetMapping("/reportes")
    public String reporte(@RequestParam(required = false) LocalDate desde,
                          @RequestParam(required = false) LocalDate hasta,
                          @RequestParam(required = false) Integer materialId,
                          @RequestParam(required = false) TipoMovimiento tipo, Model model) {
        List<Movimiento> filas;
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            model.addAttribute("errorFiltro", "La fecha inicial debe ser anterior o igual a la final.");
            filas = List.of();
        } else {
            filas = movimientos.filtrar(desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.plusDays(1).atStartOfDay(), materialId, tipo);
        }
        Map<String, Long> entradas = new TreeMap<>();
        Map<String, Long> salidas = new TreeMap<>();
        for (Movimiento fila : filas) {
            var totales = fila.getTipo() == TipoMovimiento.ENTRADA ? entradas : salidas;
            totales.merge(fila.getMaterial().getUnidadMedida(), fila.getCantidad().longValue(), Long::sum);
        }
        model.addAttribute("filas", filas);
        model.addAttribute("entradas", entradas);
        model.addAttribute("salidas", salidas);
        model.addAttribute("materiales", materiales.findAllByOrderByNombreAsc());
        model.addAttribute("materialId", materialId);
        model.addAttribute("tipo", tipo);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        return "reportes";
    }
}
