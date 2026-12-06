package com.induztek.equipos.controller;

import com.induztek.equipos.dto.InstalacionRequest;
import com.induztek.equipos.dto.InstalacionResponse;
import com.induztek.equipos.service.InstalacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Instalaciones", description = "Instalaciones (plantas o sitios) de los clientes")
@RestController
@RequestMapping("/api/instalaciones")
@RequiredArgsConstructor
public class InstalacionController {

    private final InstalacionService instalacionService;

    @Operation(summary = "Listar instalaciones",
            description = "Lista las instalaciones, opcionalmente solo las de un cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping
    public List<InstalacionResponse> listar(@RequestParam(required = false) Long clienteId) {
        return instalacionService.listar(clienteId);
    }

    @Operation(summary = "Obtener una instalación",
            description = "Devuelve una instalación por su id. Si se indica clienteId, solo la devuelve si pertenece a ese cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @GetMapping("/{id}")
    public InstalacionResponse obtener(@PathVariable Long id, @RequestParam(required = false) Long clienteId) {
        return instalacionService.obtener(id, clienteId);
    }

    @Operation(summary = "Crear instalación",
            description = "Registra una instalación de un cliente en una comuna.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstalacionResponse crear(@RequestBody InstalacionRequest datos) {
        return instalacionService.crear(datos);
    }

    @Operation(summary = "Actualizar instalación",
            description = "Modifica los datos de una instalación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @PutMapping("/{id}")
    public InstalacionResponse actualizar(@PathVariable Long id, @RequestBody InstalacionRequest datos) {
        return instalacionService.actualizar(id, datos);
    }
}
