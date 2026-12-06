package com.induztek.protocolos.controller;

import com.induztek.protocolos.dto.RecepcionRequest;
import com.induztek.protocolos.dto.VisitaRequest;
import com.induztek.protocolos.dto.VisitaResponse;
import com.induztek.protocolos.service.VisitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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

@Tag(name = "Visitas", description = "Visitas de terreno, recepción y cierre")
@RestController
@RequestMapping("/api/visitas")
@RequiredArgsConstructor
public class VisitaController {

    private static final String CABECERA_ACTOR = "X-Usuario-Id";

    private final VisitaService visitaService;

    @Operation(summary = "Listar visitas",
            description = "Lista las visitas con filtros por texto (OT), instalación, ingeniero y si están cerradas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping
    public List<VisitaResponse> listar(@RequestParam(required = false) String buscar,
                                       @RequestParam(required = false) Long instalacionId,
                                       @RequestParam(required = false) Long ingenieroId,
                                       @RequestParam(required = false) Boolean cerrada) {
        return visitaService.listar(buscar, instalacionId, ingenieroId, cerrada);
    }

    @Operation(summary = "Obtener una visita",
            description = "Devuelve una visita con sus participantes y recepción.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @GetMapping("/{id}")
    public VisitaResponse obtener(@PathVariable Long id) {
        return visitaService.obtener(id);
    }

    @Operation(summary = "Crear visita",
            description = "Programa una visita con su número de OT, instalación, ingeniero y participantes.")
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
    public VisitaResponse crear(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                @RequestBody VisitaRequest datos) {
        return visitaService.crear(actorId, datos);
    }

    @Operation(summary = "Registrar recepción",
            description = "Registra quién recibe los trabajos del cliente al terminar la visita.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado")
    })
    @PostMapping("/{id}/recepcion")
    @ResponseStatus(HttpStatus.CREATED)
    public VisitaResponse registrarRecepcion(@PathVariable Long id, @RequestBody RecepcionRequest datos) {
        return visitaService.registrarRecepcion(id, datos);
    }
}
