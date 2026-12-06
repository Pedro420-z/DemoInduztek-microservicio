package com.induztek.reportes.client;

import com.induztek.reportes.dto.EquipoExterno;
import com.induztek.reportes.dto.InstalacionExterno;
import com.induztek.reportes.dto.ProtocoloExterno;
import com.induztek.reportes.dto.UsuarioExterno;
import com.induztek.reportes.dto.VisitaExterno;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientesTest {

    @Mock
    private UsuariosFeign usuariosApi;
    @Mock
    private EquiposFeign equiposApi;
    @Mock
    private ProtocolosFeign protocolosApi;

    private UsuariosCliente usuarios;
    private EquiposCliente equipos;
    private ProtocolosCliente protocolos;

    @BeforeEach
    void preparar() {
        usuarios = new UsuariosCliente(usuariosApi);
        equipos = new EquiposCliente(equiposApi);
        protocolos = new ProtocolosCliente(protocolosApi);
    }

    private static EquipoExterno transformador() {
        return new EquipoExterno(5L, 2L, "Planta", 30L, "TR-01", 1L, "Transformador", "POTENCIA",
                null, null, null, 2015, null, null, null, null, null, null);
    }

    private static ProtocoloExterno protocolo() {
        return new ProtocoloExterno(1L, "PT-2026-0001", 4L, "OT-1", 5L, 8L, null, null, null, null, null,
                "FORMALIZADO", null, "APROBADO", false, List.of(), List.of());
    }

    private void assertNoDisponible(Runnable accion) {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, accion::run);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), error.getStatusCode().value());
    }

    @Test
    void usuarios_buscaPorIdYDevuelveVacioSiNoExiste() {
        when(usuariosApi.buscar(7L)).thenReturn(new UsuarioExterno(7L, 4L, "CLIENTE", "Cliente", "11111111-1",
                "Ana", "a@b.cl", null, true, null, null, null, false));
        when(usuariosApi.buscar(99L)).thenThrow(FallasFeign.noEncontrado());

        Optional<UsuarioExterno> usuario = usuarios.buscar(7L);

        assertTrue(usuario.isPresent());
        assertEquals("CLIENTE", usuario.get().rolCodigo());
        assertFalse(usuarios.buscar(99L).isPresent());
    }

    @Test
    void equipos_obtieneConYSinFiltroDeCliente() {
        when(equiposApi.obtener(5L, 30L)).thenReturn(transformador());
        when(equiposApi.obtener(5L, null)).thenReturn(transformador());
        when(equiposApi.obtener(5L, 31L)).thenThrow(FallasFeign.noEncontrado());

        assertEquals("TR-01", equipos.obtener(5L, 30L).get().tag());
        assertTrue(equipos.obtener(5L, null).isPresent());
        assertFalse(equipos.obtener(5L, 31L).isPresent());
    }

    @Test
    void equipos_listaEquiposEInstalaciones() {
        when(equiposApi.listar(30L)).thenReturn(List.of(transformador()));
        when(equiposApi.instalaciones(30L)).thenReturn(List.of(new InstalacionExterno(2L, 30L, "Planta Norte",
                "Ruta 5", 1L, "Santiago", 13L, "Metropolitana", null)));

        List<InstalacionExterno> instalaciones = equipos.instalaciones(30L);

        assertEquals(1, equipos.listar(30L).size());
        assertEquals("Planta Norte", instalaciones.get(0).nombre());
    }

    @Test
    void protocolos_listaProtocolosYVisitas() {
        when(protocolosApi.protocolos(5L, null, "FORMALIZADO", null)).thenReturn(List.of(protocolo()));
        when(protocolosApi.visitas(2L, true)).thenReturn(List.of(new VisitaExterno(4L, "OT-1", 2L,
                LocalDate.of(2026, 11, 16), "SOLO_PRUEBAS", 10L, List.of(20L), null, true, null)));

        assertEquals("PT-2026-0001", protocolos.protocolos(5L, null, "FORMALIZADO", null).get(0).numero());
        assertEquals("OT-1", protocolos.visitas(2L, true).get(0).numeroOt());
    }

    @Test
    void consultas_conCuerpoVacio_devuelvenVacio() {
        when(equiposApi.obtener(6L, null)).thenReturn(null);
        when(equiposApi.listar(31L)).thenReturn(null);

        assertFalse(equipos.obtener(6L, null).isPresent());
        assertTrue(equipos.listar(31L).isEmpty());
    }

    @Test
    void consultas_siElServicioFalla_lanzan503() {
        when(protocolosApi.protocolos(null, 9L, null, null)).thenThrow(FallasFeign.errorServidor());
        when(protocolosApi.visitas(99L, true)).thenThrow(FallasFeign.noEncontrado());
        when(equiposApi.obtener(5L, null)).thenThrow(FallasFeign.errorServidor());

        assertNoDisponible(() -> protocolos.protocolos(null, 9L, null, null));
        assertNoDisponible(() -> protocolos.visitas(99L, true));
        assertNoDisponible(() -> equipos.obtener(5L, null));
    }

    @Test
    void consultas_siElServicioNoRespondeONoEstaEnEureka_lanzan503() {
        when(usuariosApi.buscar(7L)).thenThrow(FallasFeign.sinConexion());
        when(equiposApi.listar(null)).thenThrow(FallasFeign.sinInstancias());

        assertNoDisponible(() -> usuarios.buscar(7L));
        assertNoDisponible(() -> equipos.listar(null));
    }
}
