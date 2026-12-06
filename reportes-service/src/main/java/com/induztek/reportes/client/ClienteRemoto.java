package com.induztek.reportes.client;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

// Base de los clientes: traduce las fallas de Feign. 404 significa que no existe y cualquier otra falla es 503.
public abstract class ClienteRemoto {

    private final String servicio;

    protected ClienteRemoto(String servicio) {
        this.servicio = servicio;
    }

    protected <T> Optional<T> consultar(Supplier<T> llamada) {
        try {
            return Optional.ofNullable(llamada.get());
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    protected <T> List<T> consultarLista(Supplier<List<T>> llamada) {
        try {
            List<T> lista = llamada.get();
            return lista == null ? List.of() : lista;
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    private ResponseStatusException noDisponible() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo consultar el servicio de " + servicio);
    }
}
