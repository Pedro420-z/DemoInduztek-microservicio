package com.induztek.equipos.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlmacenFotosTest {

    @TempDir
    Path carpeta;

    @Test
    void guardar_creaElArchivoDelEquipoYLeerLoDevuelve() throws Exception {
        AlmacenFotos almacen = new AlmacenFotos(carpeta.resolve("fotos").toString());
        byte[] contenido = {1, 2, 3};

        almacen.guardar(5L, contenido);

        assertTrue(Files.exists(carpeta.resolve("fotos").resolve("equipo-5.jpg")));
        assertArrayEquals(contenido, almacen.leer(5L).orElseThrow());
    }

    @Test
    void leer_sinArchivo_devuelveVacio() throws Exception {
        AlmacenFotos almacen = new AlmacenFotos(carpeta.toString());

        assertFalse(almacen.leer(9L).isPresent());
    }
}
