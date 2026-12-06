package com.induztek.reportes.controller;

import com.induztek.reportes.dto.ActaResponse;
import com.induztek.reportes.dto.HistorialEquipoResponse;
import com.induztek.reportes.dto.ProtocoloExterno;
import com.induztek.reportes.dto.ResumenEquipoResponse;
import com.induztek.reportes.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Reportes", description = "Consultas que combinan datos de usuarios, equipos y protocolos")
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private static final String CABECERA_ACTOR = "X-Usuario-Id";

    private final ReporteService reporteService;

    @Operation(summary = "Resumen de equipos",
            description = "Lista los equipos con su último protocolo. Un cliente solo ve los equipos de su empresa.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @GetMapping("/equipos")
    public List<ResumenEquipoResponse> equipos(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                               @RequestParam(required = false) Long clienteId) {
        return reporteService.equipos(actorId, clienteId);
    }

    @Operation(summary = "Historial de un equipo",
            description = "Devuelve el equipo con todos sus protocolos. Un cliente solo puede ver equipos de su empresa.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @GetMapping("/equipos/{id}/historial")
    public HistorialEquipoResponse historialEquipo(
            @RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId, @PathVariable Long id) {
        return reporteService.historialEquipo(actorId, id);
    }

    @Operation(summary = "Actas de visita",
            description = "Lista las actas de las visitas, opcionalmente de una instalación. Un cliente solo ve las de su empresa.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @GetMapping("/actas")
    public List<ActaResponse> actas(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                    @RequestParam(required = false) Long instalacionId) {
        return reporteService.actas(actorId, instalacionId);
    }

    @Operation(summary = "Protocolos atrasados",
            description = "Lista los protocolos que siguen sin formalizar después del plazo. No disponible para clientes.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @GetMapping("/protocolos-atrasados")
    public List<ProtocoloExterno> atrasados(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId) {
        return reporteService.atrasados(actorId);
    }
}
