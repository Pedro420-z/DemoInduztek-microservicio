package com.induztek.protocolos.controller;

import com.induztek.protocolos.dto.VisitaResponse;
import com.induztek.protocolos.service.CierreVisitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
public class CierreVisitaController {

    private static final String CABECERA_ACTOR = "X-Usuario-Id";

    private final CierreVisitaService cierreVisitaService;

    @Operation(summary = "Cerrar visita",
            description = "Cierra la visita cuando todos sus protocolos están formalizados. Solo el Técnico o el Ingeniero de la visita.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado"),
            @ApiResponse(responseCode = "503", description = "Otro microservicio no está disponible")
    })
    @PostMapping("/{id}/cierre")
    public VisitaResponse cerrar(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                 @PathVariable Long id) {
        return cierreVisitaService.cerrar(actorId, id);
    }
}
