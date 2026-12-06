package com.induztek.equipos.controller;

import com.induztek.equipos.dto.EquipoResponse;
import com.induztek.equipos.service.FotoEquipoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class FotoEquipoControllerTest {

    @Mock
    private FotoEquipoService fotoEquipoService;

    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.standaloneSetup(new FotoEquipoController(fotoEquipoService)).build();
    }

    @Test
    void subir_pasaElArchivoYQuienLoSubeAlServicio() throws Exception {
        MockMultipartFile foto = new MockMultipartFile("archivo", "placa.jpg", "image/jpeg", new byte[]{1, 2});
        EquipoResponse respuesta = new EquipoResponse(10L, 1L, "Planta Lampa", 5L, "TR-01", 1L, "Transformador",
                "PRIMARIO", null, null, null, null, null, null, null, null, null, null, "/api/equipos/10/foto");
        when(fotoEquipoService.subir(eq(3L), eq(10L), any())).thenReturn(respuesta);

        mvc.perform(multipart("/api/equipos/10/foto").file(foto).header("X-Usuario-Id", "3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/equipos/10/foto")));

        verify(fotoEquipoService).subir(eq(3L), eq(10L), any());
    }

    @Test
    void obtener_devuelveLaImagenJpg() throws Exception {
        when(fotoEquipoService.obtener(10L, 5L)).thenReturn(new byte[]{9, 8, 7});

        mvc.perform(get("/api/equipos/10/foto").param("clienteId", "5"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(content().bytes(new byte[]{9, 8, 7}));
    }
}
