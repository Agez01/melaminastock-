package com.proyectomobiliario.melaminastock.service;

import com.proyectomobiliario.melaminastock.interfaces.IMaterial;
import com.proyectomobiliario.melaminastock.interfaces.IOrdenTrabajo;
import com.proyectomobiliario.melaminastock.model.Material;
import com.proyectomobiliario.melaminastock.model.TipoMaterial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

    @Mock
    private IMaterial materialRepository;

    @Mock
    private IOrdenTrabajo ordenTrabajoRepository;

    @InjectMocks
    private MaterialService materialService;

    @Test
    void listarSinFiltroDevuelveTodosLosMateriales() {
        Material material = material(1, "TAB-01", 10, 2);
        when(materialRepository.findByActivoTrue()).thenReturn(List.of(material));

        assertThat(materialService.listar()).containsExactly(material);
    }

    @Test
    void listarConFiltroRecortaEspaciosYBuscaPorNombre() {
        Material material = material(1, "TAB-01", 10, 2);
        when(materialRepository.buscarActivosPorNombreOCodigo("tablero"))
                .thenReturn(List.of(material));

        assertThat(materialService.listar("  tablero  ")).containsExactly(material);
    }

    @Test
    void listarConFiltroTambienBuscaPorCodigo() {
        Material material = material(1, "TAB-BLA-18", 10, 2);
        when(materialRepository.buscarActivosPorNombreOCodigo("TAB-BLA"))
                .thenReturn(List.of(material));

        assertThat(materialService.listar("TAB-BLA")).containsExactly(material);
    }

    @Test
    void guardarNormalizaCodigoNombreYUnidad() {
        when(materialRepository.save(any(Material.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Material resultado = materialService.guardar(
                new Material(null, "  TAB-02  ", "  Tablero Roble  ",
                        TipoMaterial.MATERIA_PRIMA, "  plancha  ", 4, 1));

        assertThat(resultado.getCodigo()).isEqualTo("TAB-02");
        assertThat(resultado.getNombre()).isEqualTo("Tablero Roble");
        assertThat(resultado.getUnidadMedida()).isEqualTo("plancha");
    }

    @Test
    void actualizarDatosConservaElStockActual() {
        Material actual = material(1, "TAB-01", 10, 2);
        Material formulario = material(1, "TAB-01", 999, 5);
        formulario.setNombre("Tablero actualizado");

        when(materialRepository.bloquearActivo(1)).thenReturn(Optional.of(actual));
        when(materialRepository.save(any(Material.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Material resultado = materialService.actualizarDatos(formulario);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getStockActual()).isEqualTo(10);
        assertThat(resultado.getStockMinimo()).isEqualTo(5);
        assertThat(resultado.getNombre()).isEqualTo("Tablero actualizado");
    }

    @Test
    void actualizarDatosDevuelveNullSiElMaterialNoExiste() {
        when(materialRepository.bloquearActivo(99)).thenReturn(Optional.empty());

        assertThat(materialService.actualizarDatos(material(99, "TAB-99", 1, 1))).isNull();
    }

    @Test
    void listarBajoMinimoUsaLaConsultaDelRepositorio() {
        Material critico = material(2, "TAB-02", 1, 5);
        when(materialRepository.findBajoMinimo()).thenReturn(List.of(critico));

        assertThat(materialService.listarBajoMinimo()).containsExactly(critico);
        verify(materialRepository).findBajoMinimo();
    }

    @Test
    void buscarPorCodigoIgnoraCodigosVacios() {
        assertThat(materialService.buscarPorCodigo("   ")).isEmpty();
    }

    private Material material(int id, String codigo, int stock, int minimo) {
        return new Material(id, codigo, "Tablero " + codigo, TipoMaterial.MATERIA_PRIMA,
                "plancha", stock, minimo);
    }
}
