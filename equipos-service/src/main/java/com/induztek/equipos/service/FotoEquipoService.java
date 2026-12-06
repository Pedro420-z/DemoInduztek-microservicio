package com.induztek.equipos.service;

import com.induztek.equipos.dto.EquipoResponse;
import com.induztek.equipos.dto.UsuarioExterno;
import com.induztek.equipos.model.Equipo;
import com.induztek.equipos.repository.EquipoRepository;
import com.induztek.equipos.util.Roles;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

// Foto de la placa del equipo: el archivo va a AlmacenFotos y en la tabla equipo solo se guarda la URL.
@Service
@RequiredArgsConstructor
public class FotoEquipoService {

    private static final long TAMANO_MAXIMO = 5L * 1024 * 1024; // 5 MB

    private final EquipoRepository equipoRepository;
    private final ActorService actorService;
    private final AlmacenFotos almacenFotos;
    private final EquipoService equipoService;

    public EquipoResponse subir(Long actorId, Long idEquipo, MultipartFile archivo) {
        UsuarioExterno actor = actorService.exigirUsuarioActivo(actorId);
        if (Roles.CLIENTE.equals(actor.rolCodigo())) {
            throw error(HttpStatus.FORBIDDEN, "Un cliente no puede subir fotos");
        }
        Equipo equipo = buscar(idEquipo, null);
        if (archivo == null || archivo.isEmpty()) {
            throw error(HttpStatus.BAD_REQUEST, "Debes adjuntar la foto");
        }
        if (!"image/jpeg".equals(archivo.getContentType())) {
            throw error(HttpStatus.BAD_REQUEST, "La foto debe ser una imagen JPG");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw error(HttpStatus.BAD_REQUEST, "La foto no puede pesar más de 5 MB");
        }
        try {
            almacenFotos.guardar(idEquipo, archivo.getBytes());
        } catch (IOException e) {
            throw error(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la foto en el servidor");
        }
        equipo.setFotoUrl("/api/equipos/" + idEquipo + "/foto");
        equipoRepository.save(equipo);
        return equipoService.obtener(idEquipo, null);
    }

    public byte[] obtener(Long idEquipo, Long clienteId) {
        Equipo equipo = buscar(idEquipo, clienteId);
        if (equipo.getFotoUrl() == null) {
            throw error(HttpStatus.NOT_FOUND, "El equipo no tiene foto");
        }
        try {
            return almacenFotos.leer(idEquipo)
                    .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró el archivo de la foto"));
        } catch (IOException e) {
            throw error(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo leer la foto");
        }
    }

    private Equipo buscar(Long idEquipo, Long clienteId) {
        return equipoRepository.findById(idEquipo)
                .filter(equipo -> clienteId == null || clienteId.equals(equipo.getInstalacion().getClienteId()))
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Equipo no encontrado"));
    }

    private ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }
}
