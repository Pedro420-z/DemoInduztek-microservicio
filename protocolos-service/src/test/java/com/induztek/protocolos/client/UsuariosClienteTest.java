package com.induztek.protocolos.client;

import com.induztek.protocolos.dto.UsuarioExterno;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuariosClienteTest {

    @Mock
    private UsuariosFeign api;

    @InjectMocks
    private UsuariosCliente cliente;

    private static UsuarioExterno ana() {
        return new UsuarioExterno(7L, 2L, "INGENIERO", "Ingeniero", "11111111-1", "Ana Torres",
                "ana@induztek.cl", null, true, null, null, null, false);
    }

    private void assertNoDisponible(Runnable accion) {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, accion::run);
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), error.getStatusCode().value());
    }

    @Test
    void buscar_conUsuarioExistente_devuelveSusDatos() {
        when(api.buscar(7L)).thenReturn(ana());

        Optional<UsuarioExterno> usuario = cliente.buscar(7L);

        assertTrue(usuario.isPresent());
        assertEquals("Ana Torres", usuario.get().nombre());
    }

    @Test
    void buscar_conUsuarioInexistente_devuelveVacio() {
        when(api.buscar(404L)).thenThrow(FallasFeign.noEncontrado());

        assertFalse(cliente.buscar(404L).isPresent());
    }

    @Test
    void buscar_siElServicioFallaONoResponde_lanza503() {
        when(api.buscar(500L)).thenThrow(FallasFeign.errorServidor());
        when(api.buscar(7L)).thenThrow(FallasFeign.sinConexion());

        assertNoDisponible(() -> cliente.buscar(500L));
        assertNoDisponible(() -> cliente.buscar(7L));
    }

    @Test
    void listar_devuelveLosUsuarios() {
        when(api.listar()).thenReturn(List.of(ana()));

        assertEquals(1, cliente.listar().size());
    }

    @Test
    void listar_conCuerpoVacio_devuelveListaVacia() {
        when(api.listar()).thenReturn(null);

        assertTrue(cliente.listar().isEmpty());
    }

    @Test
    void listar_siElServicioNoEstaEnEureka_lanza503() {
        when(api.listar()).thenThrow(FallasFeign.sinInstancias());

        assertNoDisponible(() -> cliente.listar());
    }
}