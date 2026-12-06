package com.induztek.equipos.controller;

import com.induztek.equipos.dto.EquipoResponse;
import com.induztek.equipos.service.FotoEquipoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Fotos de equipos", description = "Foto de la placa de cada equipo (el archivo queda en el servidor y la BD guarda solo la URL)")
@RestController
@RequestMapping("/api/equipos/{id}/foto")
@RequiredArgsConstructor
public class FotoEquipoController {

    private final FotoEquipoService fotoEquipoService;

    @Operation(summary = "Subir foto de placa",
            description = "Recibe la foto (JPG, máximo 5 MB) en el campo 'archivo', la guarda en el servidor y registra su URL en el equipo. Si ya tenía foto, la reemplaza. No disponible para clientes.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Foto guardada; devuelve el equipo con su fotoUrl"),
            @ApiResponse(responseCode = "400", description = "Falta la foto, no es JPG o pesa más de 5 MB"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El equipo no existe"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EquipoResponse subir(@RequestHeader(value = "X-Usuario-Id", required = false) Long actorId,
                                @PathVariable Long id,
                                @RequestParam("archivo") MultipartFile archivo) {
        return fotoEquipoService.subir(actorId, id, archivo);
    }

    @Operation(summary = "Obtener foto de placa",
            description = "Devuelve la imagen JPG de la placa. Si se indica clienteId, solo la entrega si el equipo pertenece a ese cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Imagen JPG"),
            @ApiResponse(responseCode = "404", description = "El equipo no existe o no tiene foto")
    })
    @GetMapping(produces = MediaType.IMAGE_JPEG_VALUE)
    public byte[] obtener(@PathVariable Long id, @RequestParam(required = false) Long clienteId) {
        return fotoEquipoService.obtener(id, clienteId);
    }
}
