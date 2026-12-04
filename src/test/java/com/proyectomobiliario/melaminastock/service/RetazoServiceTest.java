package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaces.IRetazo;
import com.proyectomobiliario.melaminastock.model.EstadoOrden;
import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.OrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.Retazo;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RetazoServiceTest {

    @Mock
    private IRetazo retazoRepository;

    @Mock
    private MaterialService materialService;

    @InjectMocks
    private RetazoService retazoService;

    @Test
    void rechazaMedidasFueraDeRango() {
        assertThat(retazoService.guardar(1, 1, 0.0, 0.5, true)).isFalse();
        assertThat(retazoService.guardar(1, 1, 0.5, 4.0, true)).isFalse();

        verifyNoInteractions(retazoRepository, materialService);
    }

    @Test
    void rechazaMaterialQueNoEsTablero() {
        Material bisagra = new Material(4, "HER-BIS-35", "Bisagra", TipoMaterial.MATERIA_PRIMA,
                "par", 10, 2);
        when(materialService.buscar(4)).thenReturn(bisagra);
        when(materialService.buscarOrdenPorId(1)).thenReturn(new OrdenTrabajo(1, "OT-1", "Cliente"));

        assertThat(retazoService.guardar(4, 1, 0.5, 0.5, true)).isFalse();
        verify(retazoRepository, never()).save(any(Retazo.class));
    }

    @Test
    void guardaUnRetazoValido() {
        Material tablero = new Material(1, "TAB-01", "Tablero Melamina", TipoMaterial.MATERIA_PRIMA,
                "plancha", 10, 2);
        when(materialService.buscar(1)).thenReturn(tablero);
        when(materialService.buscarOrdenPorId(1)).thenReturn(new OrdenTrabajo(1, "OT-1", "Cliente", EstadoOrden.EN_PROCESO));

        assertThat(retazoService.guardar(1, 1, 1.20, 0.80, true)).isTrue();
        verify(retazoRepository).save(any(Retazo.class));
    }

    @Test
    void rechazaRetazoDeUnaOrdenTerminada() {
        Material tablero = new Material(1, "TAB-01", "Tablero Melamina", TipoMaterial.MATERIA_PRIMA,
                "plancha", 10, 2);
        when(materialService.buscar(1)).thenReturn(tablero);
        when(materialService.buscarOrdenPorId(1)).thenReturn(new OrdenTrabajo(1, "OT-1", "Cliente", EstadoOrden.TERMINADA));

        assertThatThrownBy(() -> retazoService.guardar(1, 1, 1.20, 0.80, true))
                .isInstanceOf(OrdenNoDisponibleException.class)
                .hasMessageContaining("terminada");
        verify(retazoRepository, never()).save(any(Retazo.class));
    }

    @Test
    void eliminarDevuelveFalseSiNoExiste() {
        when(retazoRepository.existsById(99)).thenReturn(false);

        assertThat(retazoService.eliminar(99)).isFalse();
        verify(retazoRepository, never()).deleteById(99);
    }

    @Test
    void eliminarDevuelveTrueSiExiste() {
        when(retazoRepository.existsById(1)).thenReturn(true);

        assertThat(retazoService.eliminar(1)).isTrue();
        verify(retazoRepository).deleteById(1);
    }

    @Test
    void contarDisponiblesUsaLaConsultaDelRepositorio() {
        when(retazoRepository.countByReutilizableTrue()).thenReturn(2);

        assertThat(retazoService.contarDisponibles()).isEqualTo(2);
    }

    @Test
    void listarDisponiblesFiltraLosNoReutilizables() {
        Retazo reutilizable = new Retazo(1, null, null, 1.0, 0.5, true);
        Retazo desecho = new Retazo(2, null, null, 0.2, 0.2, false);
        when(retazoRepository.findAll()).thenReturn(List.of(reutilizable, desecho));

        assertThat(retazoService.listarDisponibles()).containsExactly(reutilizable);
    }
}
