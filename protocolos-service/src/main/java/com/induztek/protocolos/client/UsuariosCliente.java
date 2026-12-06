package com.induztek.protocolos.client;

import com.induztek.protocolos.dto.UsuarioExterno;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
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
            throw noDisponible();
        }
    }

    public List<UsuarioExterno> listar() {
        try {
            List<UsuarioExterno> lista = api.listar();
            return lista == null ? List.of() : lista;
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    private ResponseStatusException noDisponible() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo consultar el servicio de usuarios");
    }
}
