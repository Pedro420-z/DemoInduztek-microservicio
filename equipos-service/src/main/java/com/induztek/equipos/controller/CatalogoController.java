package com.induztek.equipos.controller;

import com.induztek.equipos.dto.ComunaResponse;
import com.induztek.equipos.dto.RegionResponse;
import com.induztek.equipos.dto.TipoEquipoResponse;
import com.induztek.equipos.service.CatalogoService;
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

@Tag(name = "Catálogos", description = "Regiones, comunas y tipos de equipo")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    @Operation(summary = "Listar regiones",
            description = "Devuelve las regiones de Chile.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping("/regiones")
    public List<RegionResponse> regiones() {
        return catalogoService.listarRegiones();
    }

    @Operation(summary = "Listar comunas",
            description = "Devuelve las comunas, opcionalmente solo las de una región.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping("/comunas")
    public List<ComunaResponse> comunas(@RequestParam(required = false) Long regionId) {
        return catalogoService.listarComunas(regionId);
    }

    @Operation(summary = "Listar tipos de equipo",
            description = "Devuelve los tipos de equipo eléctrico (transformador, interruptor, etc.).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping("/tipos-equipo")
    public List<TipoEquipoResponse> tiposEquipo() {
        return catalogoService.listarTiposEquipo();
    }
}
