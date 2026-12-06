package com.induztek.protocolos.controller;

import com.induztek.protocolos.dto.CalibracionRequest;
import com.induztek.protocolos.dto.CalibracionResponse;
import com.induztek.protocolos.dto.InstrumentoRequest;
import com.induztek.protocolos.dto.InstrumentoResponse;
import com.induztek.protocolos.service.InstrumentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Instrumentos", description = "Instrumentos de medición y sus calibraciones")
@RestController
@RequestMapping("/api/instrumentos")
@RequiredArgsConstructor
public class InstrumentoController {

    private static final String CABECERA_ACTOR = "X-Usuario-Id";

    private final InstrumentoService instrumentoService;

    @Operation(summary = "Listar instrumentos",
            description = "Lista los instrumentos. Con soloVigentes=true devuelve solo los que tienen la calibración al día.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping
    public List<InstrumentoResponse> listar(@RequestParam(required = false) Boolean soloVigentes) {
        return instrumentoService.listar(soloVigentes);
    }

    @Operation(summary = "Obtener un instrumento",
            description = "Devuelve un instrumento por su id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @GetMapping("/{id}")
    public InstrumentoResponse obtener(@PathVariable Long id) {
        return instrumentoService.obtener(id);
    }

    @Operation(summary = "Registrar instrumento",
            description = "Registra un instrumento nuevo. Solo lo puede hacer el Jefe técnico.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstrumentoResponse crear(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                     @RequestBody InstrumentoRequest datos) {
        return instrumentoService.crear(actorId, datos);
    }

    @Operation(summary = "Actualizar instrumento",
            description = "Modifica los datos de un instrumento. Solo lo puede hacer el Jefe técnico.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @PutMapping("/{id}")
    public InstrumentoResponse actualizar(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                          @PathVariable Long id,
                                          @RequestBody InstrumentoRequest datos) {
        return instrumentoService.actualizar(actorId, id, datos);
    }

    @Operation(summary = "Historial de calibraciones",
            description = "Devuelve las calibraciones registradas de un instrumento.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @GetMapping("/{id}/calibraciones")
    public List<CalibracionResponse> historial(@PathVariable Long id) {
        return instrumentoService.historial(id);
    }

    @Operation(summary = "Registrar calibración",
            description = "Agrega una calibración al instrumento y actualiza su vencimiento. Solo lo puede hacer el Jefe técnico.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @PostMapping("/{id}/calibraciones")
    @ResponseStatus(HttpStatus.CREATED)
    public InstrumentoResponse registrarCalibracion(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                                    @PathVariable Long id,
                                                    @RequestBody CalibracionRequest datos) {
        return instrumentoService.registrarCalibracion(actorId, id, datos);
    }
}
