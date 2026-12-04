package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaces.IMovimiento;
import com.proyectomobiliario.melaminastock.model.EstadoOrden;
import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.Movimiento;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import com.proyectomobiliario.melaminastock.model.TipoMovimiento;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

    @Mock
    private IMovimiento movimientoRepository;

    @Mock
    private MaterialService materialService;

    @InjectMocks
    private MovimientoService movimientoService;

    @Test
    void unaEntradaValidaSumaStockYRegistraMovimiento() {
        Material material = material(1, 10);
        when(materialService.buscar(1)).thenReturn(material);

        boolean resultado = movimientoService.registrarEntrada(1, 5);

        assertThat(resultado).isTrue();
        assertThat(material.getStockActual()).isEqualTo(15);
        verify(materialService).guardar(material);
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void unaEntradaGuardaElResponsableYLaObservacionLimpia() {
        Material material = material(1, 10);
        when(materialService.buscar(1)).thenReturn(material);

        assertThat(movimientoService.registrarEntrada(1, 5, "almacen", "  Guía 001-2345  ")).isTrue();

        ArgumentCaptor<Movimiento> guardado = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepository).save(guardado.capture());
        assertThat(guardado.getValue().getUsuario()).isEqualTo("almacen");
        assertThat(guardado.getValue().getObservacion()).isEqualTo("Guía 001-2345");
        assertThat(guardado.getValue().getTipo()).isEqualTo(TipoMovimiento.ENTRADA);
    }

    @Test
    void unaObservacionVaciaSeGuardaComoNula() {
        Material material = material(1, 10);
        OrdenTrabajo orden = new OrdenTrabajo(1, "OT-2026-001", "Cliente", EstadoOrden.EN_PROCESO);
        when(materialService.buscar(1)).thenReturn(material);
        when(materialService.buscarOrdenPorId(1)).thenReturn(orden);

        movimientoService.registrarSalida(1, 2, 1, "taller", "   ");

        ArgumentCaptor<Movimiento> guardado = ArgumentCaptor.forClass(Movimiento.class);
        verify(movimientoRepository).save(guardado.capture());
        assertThat(guardado.getValue().getUsuario()).isEqualTo("taller");
        assertThat(guardado.getValue().getObservacion()).isNull();
        assertThat(guardado.getValue().getOrdenTrabajo()).isSameAs(orden);
    }

    @Test
    void unaObservacionDeMasDe255CaracteresSeRechaza() {
        assertThat(movimientoService.registrarEntrada(1, 5, "almacen", "x".repeat(256))).isFalse();

        verifyNoInteractions(materialService, movimientoRepository);
    }

    @Test
    void unaEntradaConCantidadInvalidaNoHaceNada() {
        assertThat(movimientoService.registrarEntrada(1, 0)).isFalse();

        verifyNoInteractions(materialService, movimientoRepository);
    }

    @Test
    void unaSalidaMayorAlStockLanzaExcepcionYNoDescuenta() {
        Material material = material(1, 3);
        when(materialService.buscar(1)).thenReturn(material);

        assertThatThrownBy(() -> movimientoService.registrarSalida(1, 5, 1))
                .isInstanceOf(StockInsuficienteException.class)
                .hasMessageContaining("Stock insuficiente");

        assertThat(material.getStockActual()).isEqualTo(3);
        verify(materialService, never()).guardar(any(Material.class));
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void unaSalidaValidaDescuentaStockYAsociaLaOrden() {
        Material material = material(1, 10);
        OrdenTrabajo orden = new OrdenTrabajo(1, "OT-2026-001", "Cliente", EstadoOrden.EN_PROCESO);
        when(materialService.buscar(1)).thenReturn(material);
        when(materialService.buscarOrdenPorId(1)).thenReturn(orden);

        Material resultado = movimientoService.registrarSalida(1, 4, 1);

        assertThat(resultado).isSameAs(material);
        assertThat(material.getStockActual()).isEqualTo(6);
        verify(materialService).guardar(material);
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void unaSalidaParaUnaOrdenQueNoEstaEnProcesoSeRechazaSinDescontar() {
        Material material = material(1, 10);
        OrdenTrabajo pendiente = new OrdenTrabajo(1, "OT-2026-009", "Cliente", EstadoOrden.PENDIENTE);
        when(materialService.buscar(1)).thenReturn(material);
        when(materialService.buscarOrdenPorId(1)).thenReturn(pendiente);

        assertThatThrownBy(() -> movimientoService.registrarSalida(1, 4, 1))
                .isInstanceOf(OrdenNoDisponibleException.class)
                .hasMessageContaining("OT-2026-009");

        assertThat(material.getStockActual()).isEqualTo(10);
        verify(materialService, never()).guardar(any(Material.class));
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void unaSalidaSinOrdenNoSeRegistra() {
        assertThat(movimientoService.registrarSalida(1, 1, null)).isNull();

        verifyNoInteractions(materialService, movimientoRepository);
    }

    private Material material(int id, int stock) {
        return new Material(id, "TAB-0" + id, "Tablero", TipoMaterial.MATERIA_PRIMA,
                "plancha", stock, 2);
    }
}
