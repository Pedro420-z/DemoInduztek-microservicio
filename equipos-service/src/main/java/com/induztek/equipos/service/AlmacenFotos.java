package com.induztek.equipos.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

// Guarda las fotos de placa como archivos en una carpeta del servidor.
// En la base de datos queda solo la URL; el archivo de cada equipo se llama equipo-<id>.jpg.
@Component
public class AlmacenFotos {

    private final Path carpeta;

    public AlmacenFotos(@Value("${induztek.fotos.directorio:fotos-equipos}") String directorio) {
        this.carpeta = Path.of(directorio).toAbsolutePath();
    }

    public void guardar(Long idEquipo, byte[] contenido) throws IOException {
        Files.createDirectories(carpeta);
        Files.write(archivo(idEquipo), contenido);
    }

    public Optional<byte[]> leer(Long idEquipo) throws IOException {
        Path archivo = archivo(idEquipo);
        return Files.exists(archivo) ? Optional.of(Files.readAllBytes(archivo)) : Optional.empty();
    }

    private Path archivo(Long idEquipo) {
        return carpeta.resolve("equipo-" + idEquipo + ".jpg");
    }
}
