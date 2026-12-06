package com.induztek.equipos.controller;

import com.induztek.equipos.dto.EquipoRequest;
import com.induztek.equipos.dto.EquipoResponse;
import com.induztek.equipos.service.EquipoService;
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

@Tag(name = "Equipos", description = "Equipos eléctricos de las instalaciones de los clientes")
@RestController
@RequestMapping("/api/equipos")
@RequiredArgsConstructor
public class EquipoController {

    private final EquipoService equipoService;

    @Operation(summary = "Listar equipos",
            description = "Lista los equipos, con filtros por cliente, instalación, tipo y texto (TAG, marca o serie).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping
    public List<EquipoResponse> listar(@RequestParam(required = false) Long clienteId,
                                       @RequestParam(required = false) Long instalacionId,
                                       @RequestParam(required = false) Long tipoEquipoId,
                                       @RequestParam(required = false) String buscar) {
        return equipoService.listar(clienteId, instalacionId, tipoEquipoId, buscar);
    }

    @Operation(summary = "Obtener un equipo",
            description = "Devuelve un equipo por su id. Si se indica clienteId, solo lo devuelve si pertenece a ese cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @GetMapping("/{id}")
    public EquipoResponse obtener(@PathVariable Long id, @RequestParam(required = false) Long clienteId) {
        return equipoService.obtener(id, clienteId);
    }

    @Operation(summary = "Registrar equipo",
            description = "Da de alta un equipo en una instalación. El TAG no se puede repetir dentro de la instalación.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipoResponse crear(@RequestBody EquipoRequest datos) {
        return equipoService.crear(datos);
    }

    @Operation(summary = "Actualizar equipo",
            description = "Modifica los datos de un equipo. Solo lo puede hacer el Jefe técnico.")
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
    public EquipoResponse actualizar(@RequestHeader(value = "X-Usuario-Id", required = false) Long actorId,
                                     @PathVariable Long id, @RequestBody EquipoRequest datos) {
        return equipoService.actualizar(actorId, id, datos);
    }
}
