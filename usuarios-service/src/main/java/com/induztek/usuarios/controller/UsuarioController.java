package com.induztek.usuarios.controller;

import com.induztek.usuarios.dto.ActualizarPerfilRequest;
import com.induztek.usuarios.dto.CambiarContrasenaRequest;
import com.induztek.usuarios.dto.CambiarEstadoRequest;
import com.induztek.usuarios.dto.ConfirmarRecuperacionRequest;
import com.induztek.usuarios.dto.CrearUsuarioRequest;
import com.induztek.usuarios.dto.LoginRequest;
import com.induztek.usuarios.dto.RecuperacionRequest;
import com.induztek.usuarios.dto.RecuperacionResponse;
import com.induztek.usuarios.dto.UsuarioResponse;
import com.induztek.usuarios.service.UsuarioService;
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

@Tag(name = "Usuarios", description = "Cuentas de usuario, inicio de sesión y contraseñas")
@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private static final String CABECERA_ACTOR = "X-Usuario-Id";

    private final UsuarioService usuarioService;

    @Operation(summary = "Listar usuarios",
            description = "Lista los usuarios. Se puede filtrar por texto (nombre, correo o RUT) y por rol.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa")
    })
    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) String buscar,
                                        @RequestParam(required = false) Long rolId) {
        return usuarioService.listar(buscar, rolId);
    }

    @Operation(summary = "Obtener un usuario",
            description = "Devuelve los datos de un usuario por su id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return usuarioService.obtener(id);
    }

    @Operation(summary = "Crear usuario",
            description = "Crea una cuenta de personal o de cliente. Solo el Jefe técnico puede crear personal. La cuenta nueva queda obligada a cambiar la contraseña.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Recurso creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "409", description = "Conflicto con el estado actual o con un dato ya registrado")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                 @RequestBody CrearUsuarioRequest datos) {
        return usuarioService.crear(actorId, datos);
    }

    @Operation(summary = "Iniciar sesión",
            description = "Valida correo y contraseña y devuelve los datos del usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos"),
            @ApiResponse(responseCode = "403", description = "La cuenta está inactiva")
    })
    @PostMapping("/login")
    public UsuarioResponse iniciarSesion(@RequestBody LoginRequest datos) {
        return usuarioService.iniciarSesion(datos);
    }

    @Operation(summary = "Actualizar perfil",
            description = "Modifica los datos de contacto de un usuario. Cada usuario edita su propio perfil; el Jefe técnico puede editar cualquiera.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @PutMapping("/{id}")
    public UsuarioResponse actualizarPerfil(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                            @PathVariable Long id,
                                            @RequestBody ActualizarPerfilRequest datos) {
        return usuarioService.actualizarPerfil(actorId, id, datos);
    }

    @Operation(summary = "Cambiar contraseña",
            description = "Cambia la contraseña verificando la contraseña actual.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operación exitosa, sin contenido"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "La contraseña actual es incorrecta"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @PutMapping("/{id}/contrasena")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarContrasena(@PathVariable Long id, @RequestBody CambiarContrasenaRequest datos) {
        usuarioService.cambiarContrasena(id, datos);
    }

    @Operation(summary = "Activar o desactivar cuenta",
            description = "Activa o desactiva una cuenta. Solo lo puede hacer el Jefe técnico.")
    @Parameter(name = "X-Usuario-Id", in = ParameterIn.HEADER, description = "Id del usuario que realiza la acción (lo envía la app en cada petición)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o incompletos"),
            @ApiResponse(responseCode = "401", description = "Falta el encabezado X-Usuario-Id o el usuario no existe"),
            @ApiResponse(responseCode = "403", description = "El usuario no tiene permiso para esta acción"),
            @ApiResponse(responseCode = "404", description = "El recurso no existe")
    })
    @PutMapping("/{id}/estado")
    public UsuarioResponse cambiarEstado(@RequestHeader(value = CABECERA_ACTOR, required = false) Long actorId,
                                         @PathVariable Long id,
                                         @RequestBody CambiarEstadoRequest datos) {
        return usuarioService.cambiarEstado(actorId, id, datos.activo());
    }

    @Operation(summary = "Solicitar recuperación de contraseña",
            description = "Genera un código de 6 dígitos y lo envía al correo de la cuenta.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Operación exitosa"),
            @ApiResponse(responseCode = "403", description = "La cuenta está inactiva"),
            @ApiResponse(responseCode = "404", description = "No existe una cuenta con ese correo")
    })
    @PostMapping("/recuperacion")
    public RecuperacionResponse solicitarRecuperacion(@RequestBody RecuperacionRequest datos) {
        return usuarioService.solicitarRecuperacion(datos.correo());
    }

    @Operation(summary = "Confirmar recuperación de contraseña",
            description = "Valida el código recibido por correo y asigna la contraseña nueva.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Operación exitosa, sin contenido"),
            @ApiResponse(responseCode = "400", description = "Código inválido o expirado, o contraseña no válida"),
            @ApiResponse(responseCode = "403", description = "La cuenta está inactiva"),
            @ApiResponse(responseCode = "404", description = "No existe una cuenta con ese correo")
    })
    @PostMapping("/recuperacion/confirmar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmarRecuperacion(@RequestBody ConfirmarRecuperacionRequest datos) {
        usuarioService.confirmarRecuperacion(datos);
    }
}
