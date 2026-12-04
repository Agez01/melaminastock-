package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaces.IOrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.EstadoOrden;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas del servicio de órdenes de trabajo con el repositorio simulado (Mockito). */
@ExtendWith(MockitoExtension.class)
class OrdenTrabajoServiceTest {

    @Mock
    private IOrdenTrabajo ordenTrabajoRepository;

    @InjectMocks
    private OrdenTrabajoService ordenTrabajoService;

    @Test
    void unaOrdenNuevaNacePendienteYSeGuardaConLosDatosLimpios() {
        OrdenTrabajo formulario = new OrdenTrabajo(null, "  OT-2026-004 ", " Cliente Nuevo ");
        formulario.setFechaInicio(LocalDate.of(2026, 12, 1));
        when(ordenTrabajoRepository.save(any(OrdenTrabajo.class))).thenAnswer(i -> i.getArgument(0));

        OrdenTrabajo guardada = ordenTrabajoService.guardar(formulario);

        assertThat(guardada.getCodigo()).isEqualTo("OT-2026-004");
        assertThat(guardada.getCliente()).isEqualTo("Cliente Nuevo");
        assertThat(guardada.getEstado()).isEqualTo(EstadoOrden.PENDIENTE);
        assertThat(guardada.getFechaInicio()).isEqualTo(LocalDate.of(2026, 12, 1));
    }

    @Test
    void editarUnaOrdenQueYaNoExisteDevuelveNull() {
        when(ordenTrabajoRepository.findById(99)).thenReturn(Optional.empty());

        assertThat(ordenTrabajoService.guardar(new OrdenTrabajo(99, "OT-X", "Cliente"))).isNull();
        verify(ordenTrabajoRepository, never()).save(any(OrdenTrabajo.class));
    }

    @Test
    void cerrarDejaLaOrdenTerminada() {
        OrdenTrabajo orden = new OrdenTrabajo(1, "OT-2026-001", "Cliente", EstadoOrden.EN_PROCESO);
        when(ordenTrabajoRepository.findById(1)).thenReturn(Optional.of(orden));

        assertThat(ordenTrabajoService.cerrar(1)).isTrue();
        assertThat(orden.getEstado()).isEqualTo(EstadoOrden.TERMINADA);
        assertThat(orden.estaEnProceso()).isFalse();
        verify(ordenTrabajoRepository).save(orden);
    }

    @Test
    void cerrarUnaOrdenInexistenteDevuelveFalse() {
        when(ordenTrabajoRepository.findById(5)).thenReturn(Optional.empty());

        assertThat(ordenTrabajoService.cerrar(5)).isFalse();
        verify(ordenTrabajoRepository, never()).save(any(OrdenTrabajo.class));
    }

    @Test
    void elCodigoSoloEstaDisponibleSiNoLoUsaOtraOrden() {
        OrdenTrabajo existente = new OrdenTrabajo(1, "OT-2026-001", "Cliente");
        when(ordenTrabajoRepository.findByCodigo("OT-2026-001")).thenReturn(Optional.of(existente));
        when(ordenTrabajoRepository.findByCodigo("OT-2026-050")).thenReturn(Optional.empty());

        assertThat(ordenTrabajoService.codigoDisponible("OT-2026-001", null)).isFalse();
        assertThat(ordenTrabajoService.codigoDisponible("OT-2026-001", 2)).isFalse();
        assertThat(ordenTrabajoService.codigoDisponible("OT-2026-001", 1)).isTrue();
        assertThat(ordenTrabajoService.codigoDisponible("OT-2026-050", null)).isTrue();
    }
}
