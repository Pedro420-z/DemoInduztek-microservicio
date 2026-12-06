package com.induztek.protocolos.controller;

import com.induztek.protocolos.dto.MotivoRequest;
import com.induztek.protocolos.dto.ProtocoloActualizacionRequest;
import com.induztek.protocolos.dto.ProtocoloRequest;
import com.induztek.protocolos.dto.ProtocoloResponse;
import com.induztek.protocolos.dto.PruebaRequest;
import com.induztek.protocolos.dto.PruebaResponse;
import com.induztek.protocolos.model.EstadoProtocolo;
import com.induztek.protocolos.service.ProtocoloService;
import com.induztek.protocolos.service.PruebaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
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

@Tag(name = "Protocolos", description = "Protocolos de prueba y mantención, sus pruebas y su revisión")
@RestController
@RequestMapping("/api/protocolos")
@RequiredArgsConstructor
public class ProtocoloController {

    private static final String CABECERA_ACTOR = "X-Usuario-Id";

    private final ProtocoloService protocoloService;
    private final PruebaService pruebaService;

    @Operation(summary = "Listar protocolos",
            description = "Lista los protocolos con filtros por texto, visita, equipo, estado y atrasados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping
    public List<ProtocoloResponse> listar(@RequestParam(required = false) String buscar,
                                          @RequestParam(required = false) Long visitaId,
                                          @RequestParam(required = false) Long equipoId,
                                          @RequestParam(required = false) EstadoProtocolo estado,
                                          @RequestParam(required = false) Boolean atrasados) {
        return protocoloService.listar(buscar, visitaId, equipoId, estado, atrasados);
    }

    @Operation(summary = "Obtener un protocolo",
            description = "Devuelve el protocolo con sus pruebas, mediciones e historial de estados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @GetMapping("/{id}")
    public ProtocoloResponse obtener(@PathVariable Long id) {
        return protocoloService.obtener(id);
    }

    @Operation(summary = "Crear protocolo",
            description = "Crea un protocolo en borrador para un equipo dentro de una visita.")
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
    public ProtocoloResponse crear(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                   @RequestBody ProtocoloRequest datos) {
        return protocoloService.crear(actorId, datos);
    }

    @Operation(summary = "Actualizar protocolo",
            description = "Actualiza condiciones ambientales, mantenimiento u observaciones de un protocolo editable.")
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
    public ProtocoloResponse actualizar(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                        @PathVariable Long id,
                                        @RequestBody ProtocoloActualizacionRequest datos) {
        return protocoloService.actualizar(actorId, id, datos);
    }

    @Operation(summary = "Registrar prueba",
            description = "Agrega una prueba con sus mediciones y calcula su resultado. No se puede repetir la misma prueba para el mismo elemento y momento.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @PostMapping("/{id}/pruebas")
    @ResponseStatus(HttpStatus.CREATED)
    public PruebaResponse registrarPrueba(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                          @PathVariable Long id,
                                          @RequestBody PruebaRequest datos) {
        return pruebaService.registrar(actorId, id, datos);
    }

    @Operation(summary = "Eliminar prueba",
            description = "Elimina una prueba de un protocolo editable.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operación exitosa, sin contenido"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @DeleteMapping("/{id}/pruebas/{pruebaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPrueba(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                               @PathVariable Long id,
                               @PathVariable Long pruebaId) {
        pruebaService.eliminar(actorId, id, pruebaId);
    }

    @Operation(summary = "Registrar en terreno",
            description = "Pasa el protocolo a REGISTRADO_TERRENO cuando tiene condiciones ambientales y todas sus pruebas.")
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
    @PostMapping("/{id}/registrar")
    public ProtocoloResponse registrarEnTerreno(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                                @PathVariable Long id) {
        return protocoloService.registrarEnTerreno(actorId, id);
    }

    @Operation(summary = "Observar protocolo",
            description = "Devuelve el protocolo con observaciones. Solo Ingeniero o Jefe técnico; el motivo es obligatorio.")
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
    @PostMapping("/{id}/observar")
    public ProtocoloResponse observar(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                      @PathVariable Long id,
                                      @RequestBody MotivoRequest datos) {
        return protocoloService.observar(actorId, id, datos);
    }

    @Operation(summary = "Formalizar protocolo",
            description = "Aprueba el protocolo registrado en terreno. Solo Ingeniero o Jefe técnico.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @PostMapping("/{id}/formalizar")
    public ProtocoloResponse formalizar(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                        @PathVariable Long id) {
        return protocoloService.formalizar(actorId, id);
    }

    @Operation(summary = "Anular protocolo",
            description = "Anula el protocolo. Solo Ingeniero o Jefe técnico; el motivo es obligatorio.")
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
    @PostMapping("/{id}/anular")
    public ProtocoloResponse anular(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                    @PathVariable Long id,
                                    @RequestBody MotivoRequest datos) {
        return protocoloService.anular(actorId, id, datos);
    }
}
