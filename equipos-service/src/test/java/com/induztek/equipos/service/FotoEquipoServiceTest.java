package com.induztek.equipos.service;

import com.induztek.equipos.dto.EquipoResponse;
import com.induztek.equipos.dto.UsuarioExterno;
import com.induztek.equipos.model.Equipo;
import com.induztek.equipos.model.Instalacion;
import com.induztek.equipos.repository.EquipoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FotoEquipoServiceTest {

    @Mock
    private EquipoRepository equipoRepository;

    @Mock
    private ActorService actorService;

    @Mock
    private AlmacenFotos almacenFotos;

    @Mock
    private EquipoService equipoService;

    private FotoEquipoService servicio;

    private final Instalacion planta = Instalacion.builder().id(1L).clienteId(5L).nombre("Planta Lampa").build();
    private final MockMultipartFile foto =
            new MockMultipartFile("archivo", "placa.jpg", "image/jpeg", new byte[]{1, 2, 3});

    @BeforeEach
    void preparar() {
        servicio = new FotoEquipoService(equipoRepository, actorService, almacenFotos, equipoService);
    }

    private UsuarioExterno usuario(String rol) {
        return new UsuarioExterno(3L, 1L, rol, rol, "11111111-1", "Diego Soto",
                "diego@induztek.cl", null, true, null, null, null, false);
    }

    private Equipo equipo(String fotoUrl) {
        return Equipo.builder().id(10L).instalacion(planta).tag("TR-01").fotoUrl(fotoUrl).build();
    }

    private int codigo(ResponseStatusException error) {
        return error.getStatusCode().value();
    }

    @Test
    void subir_guardaElArchivoYEnLaBdSoloLaUrl() throws Exception {
        Equipo equipo = equipo(null);
        EquipoResponse respuesta = mock(EquipoResponse.class);
        when(actorService.exigirUsuarioActivo(3L)).thenReturn(usuario("TECNICO"));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo));
        when(equipoService.obtener(10L, null)).thenReturn(respuesta);

        assertEquals(respuesta, servicio.subir(3L, 10L, foto));

        verify(almacenFotos).guardar(10L, new byte[]{1, 2, 3});
        assertEquals("/api/equipos/10/foto", equipo.getFotoUrl());
        verify(equipoRepository).save(equipo);
    }

    @Test
    void subir_comoCliente_lanza403() {
        when(actorService.exigirUsuarioActivo(7L)).thenReturn(usuario("CLIENTE"));

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> servicio.subir(7L, 10L, foto));

        assertEquals(403, codigo(error));
        verify(equipoRepository, never()).save(any());
    }

    @Test
    void subir_conArchivoVacioONoJpg_lanza400() {
        when(actorService.exigirUsuarioActivo(3L)).thenReturn(usuario("TECNICO"));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo(null)));
        MockMultipartFile vacia = new MockMultipartFile("archivo", "placa.jpg", "image/jpeg", new byte[0]);
        MockMultipartFile png = new MockMultipartFile("archivo", "placa.png", "image/png", new byte[]{1});

        assertEquals(400, codigo(assertThrows(ResponseStatusException.class, () -> servicio.subir(3L, 10L, vacia))));
        assertEquals(400, codigo(assertThrows(ResponseStatusException.class, () -> servicio.subir(3L, 10L, png))));
        assertEquals(400, codigo(assertThrows(ResponseStatusException.class, () -> servicio.subir(3L, 10L, null))));
    }

    @Test
    void subir_conFotoDeMasDe5Mb_lanza400() {
        when(actorService.exigirUsuarioActivo(3L)).thenReturn(usuario("TECNICO"));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo(null)));
        MockMultipartFile grande = new MockMultipartFile("archivo", "placa.jpg", "image/jpeg", new byte[5 * 1024 * 1024 + 1]);

        assertEquals(400, codigo(assertThrows(ResponseStatusException.class, () -> servicio.subir(3L, 10L, grande))));
    }

    @Test
    void subir_aEquipoInexistente_lanza404() {
        when(actorService.exigirUsuarioActivo(3L)).thenReturn(usuario("INGENIERO"));
        when(equipoRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(404, codigo(assertThrows(ResponseStatusException.class, () -> servicio.subir(3L, 99L, foto))));
    }

    @Test
    void subir_siFallaElDisco_lanza500YNoGuardaLaUrl() throws Exception {
        when(actorService.exigirUsuarioActivo(3L)).thenReturn(usuario("TECNICO"));
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo(null)));
        doThrow(new IOException("disco lleno")).when(almacenFotos).guardar(any(), any());

        assertEquals(500, codigo(assertThrows(ResponseStatusException.class, () -> servicio.subir(3L, 10L, foto))));
        verify(equipoRepository, never()).save(any());
    }

    @Test
    void obtener_devuelveLosBytesDeLaFoto() throws Exception {
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo("/api/equipos/10/foto")));
        when(almacenFotos.leer(10L)).thenReturn(Optional.of(new byte[]{9, 8}));

        assertArrayEquals(new byte[]{9, 8}, servicio.obtener(10L, 5L));
    }

    @Test
    void obtener_sinFotoOSinArchivoODeOtroCliente_lanza404() throws Exception {
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo(null)));
        assertEquals(404, codigo(assertThrows(ResponseStatusException.class, () -> servicio.obtener(10L, null))));

        when(equipoRepository.findById(11L)).thenReturn(Optional.of(equipo("/api/equipos/11/foto")));
        when(almacenFotos.leer(11L)).thenReturn(Optional.empty());
        assertEquals(404, codigo(assertThrows(ResponseStatusException.class, () -> servicio.obtener(11L, null))));

        assertEquals(404, codigo(assertThrows(ResponseStatusException.class, () -> servicio.obtener(10L, 6L))));
    }

    @Test
    void obtener_siFallaLaLectura_lanza500() throws Exception {
        when(equipoRepository.findById(10L)).thenReturn(Optional.of(equipo("/api/equipos/10/foto")));
        when(almacenFotos.leer(10L)).thenThrow(new IOException("sin permiso"));

        assertEquals(500, codigo(assertThrows(ResponseStatusException.class, () -> servicio.obtener(10L, null))));
    }
}
