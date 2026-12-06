package com.induztek.protocolos.controller;

import com.induztek.protocolos.dto.TipoPruebaResponse;
import com.induztek.protocolos.service.CatalogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Tipos de prueba", description = "Pruebas eléctricas disponibles por tipo de equipo")
@RestController
@RequestMapping("/api/tipos-prueba")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    @Operation(summary = "Listar tipos de prueba",
            description = "Devuelve los tipos de prueba con sus parámetros. Con tipoEquipoId devuelve solo los que aplican a ese tipo de equipo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping
    public List<TipoPruebaResponse> listar(@RequestParam(required = false) Long tipoEquipoId) {
        return catalogoService.listarTiposPrueba(tipoEquipoId);
    }
}
