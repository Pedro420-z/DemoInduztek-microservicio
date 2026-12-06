package com.induztek.protocolos.client;

import com.induztek.protocolos.dto.ComunaExterno;
import com.induztek.protocolos.dto.EquipoExterno;
import com.induztek.protocolos.dto.EquipoNuevo;
import com.induztek.protocolos.dto.InstalacionExterno;
import com.induztek.protocolos.dto.InstalacionNueva;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquiposClienteTest {

    @Mock
    private EquiposFeign api;

    @InjectMocks
    private EquiposCliente cliente;

    private static EquipoExterno transformador() {
        return new EquipoExterno(5L, 2L, "Planta", 30L, "TR-01", 1L, "Transformador", "POTENCIA",
                null, null, null, 2015, new BigDecimal("1000"), new BigDecimal("13.2"), new BigDecimal("0.4"),
                null, new BigDecimal("150.5"), null);
    }

    private static InstalacionExterno planta() {
        return new InstalacionExterno(2L, 30L, "Planta Norte", "Ruta 5", 1L, "Santiago", 13L, "Metropolitana", null);
    }

    private void assertNoDisponible(Runnable accion) {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, accion::run);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), error.getStatusCode().value());
    }

    @Test
    void buscar_conEquipoExistente_devuelveSusDatos() {
        when(api.buscar(5L)).thenReturn(transformador());

        Optional<EquipoExterno> equipo = cliente.buscar(5L);

        assertTrue(equipo.isPresent());
        assertEquals("TR-01", equipo.get().tag());
        assertEquals(new BigDecimal("150.5"), equipo.get().maxContactosUohm());
    }

    @Test
    void buscar_conEquipoInexistente_devuelveVacio() {
        when(api.buscar(404L)).thenThrow(FallasFeign.noEncontrado());

        assertFalse(cliente.buscar(404L).isPresent());
    }

    @Test
    void buscar_siElServicioFallaONoResponde_lanza503() {
        when(api.buscar(500L)).thenThrow(FallasFeign.errorServidor());
        when(api.buscar(5L)).thenThrow(FallasFeign.sinConexion());

        assertNoDisponible(() -> cliente.buscar(500L));
        assertNoDisponible(() -> cliente.buscar(5L));
    }

    @Test
    void buscarInstalacion_existenteOInexistente() {
        when(api.buscarInstalacion(2L)).thenReturn(planta());
        when(api.buscarInstalacion(404L)).thenThrow(FallasFeign.noEncontrado());

        assertEquals("Planta Norte", cliente.buscarInstalacion(2L).get().nombre());
        assertFalse(cliente.buscarInstalacion(404L).isPresent());
    }

    @Test
    void buscarInstalacion_siElServicioFalla_lanza503() {
        when(api.buscarInstalacion(500L)).thenThrow(FallasFeign.errorServidor());

        assertNoDisponible(() -> cliente.buscarInstalacion(500L));
    }

    @Test
    void listas_devuelvenLosDatosOVacioSiNoHayCuerpo() {
        when(api.comunas()).thenReturn(List.of(new ComunaExterno(1L, "Lampa")));
        when(api.instalaciones(30L)).thenReturn(List.of(planta()));
        when(api.equipos(30L)).thenReturn(null);

        assertEquals("Lampa", cliente.comunas().get(0).nombre());
        assertEquals(1, cliente.instalaciones(30L).size());
        assertTrue(cliente.equipos(30L).isEmpty());
    }

    @Test
    void listas_siElServicioNoEstaEnEureka_lanzan503() {
        when(api.comunas()).thenThrow(FallasFeign.sinInstancias());
        when(api.instalaciones(30L)).thenThrow(FallasFeign.sinInstancias());
        when(api.equipos(30L)).thenThrow(FallasFeign.sinInstancias());

        assertNoDisponible(() -> cliente.comunas());
        assertNoDisponible(() -> cliente.instalaciones(30L));
        assertNoDisponible(() -> cliente.equipos(30L));
    }

    @Test
    void crear_devuelveLoCreadoYLanza503SiFalla() {
        InstalacionNueva nueva = new InstalacionNueva(30L, "Planta Norte", "Ruta 5", 1L, null);
        when(api.crearInstalacion(nueva)).thenReturn(planta());
        when(api.crearEquipo(any())).thenThrow(FallasFeign.sinConexion());

        assertEquals(2L, cliente.crearInstalacion(nueva).id());
        assertNoDisponible(() -> cliente.crearEquipo(new EquipoNuevo(2L, "TR-02", 1L, null, null, null,
                null, null, null, null, null, null, null)));
    }

    @Test
    void crearInstalacion_siElServicioFalla_lanza503() {
        when(api.crearInstalacion(any())).thenThrow(FallasFeign.errorServidor());

        assertNoDisponible(() -> cliente.crearInstalacion(new InstalacionNueva(30L, "X", "Y", 1L, null)));
    }

    @Test
    void crearEquipo_devuelveElEquipoCreado() {
        when(api.crearEquipo(any())).thenReturn(transformador());

        assertEquals("TR-01", cliente.crearEquipo(new EquipoNuevo(2L, "TR-01", 1L, null, null, null,
                null, null, null, null, null, null, null)).tag());
    }
}
