package com.induztek.equipos.client;

import com.induztek.equipos.dto.UsuarioExterno;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

// Envuelve al cliente Feign: 404 significa que no existe y cualquier otra falla se informa como 503.
@Component
public class UsuariosCliente {

    private final UsuariosFeign api;

    public UsuariosCliente(UsuariosFeign api) {
        this.api = api;
    }

    public Optional<UsuarioExterno> buscar(Long id) {
        try {
            return Optional.ofNullable(api.buscar(id));
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo consultar el servicio de usuarios");
        }
    }
}
