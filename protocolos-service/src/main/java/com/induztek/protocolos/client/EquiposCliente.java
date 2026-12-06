package com.induztek.protocolos.client;

import com.induztek.protocolos.dto.ComunaExterno;
import com.induztek.protocolos.dto.EquipoExterno;
import com.induztek.protocolos.dto.EquipoNuevo;
import com.induztek.protocolos.dto.InstalacionExterno;
import com.induztek.protocolos.dto.InstalacionNueva;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

// Envuelve al cliente Feign: 404 significa que no existe y cualquier otra falla se informa como 503.
@Component
public class EquiposCliente {

    private final EquiposFeign api;

    public EquiposCliente(EquiposFeign api) {
        this.api = api;
    }

    public Optional<EquipoExterno> buscar(Long id) {
        try {
            return Optional.ofNullable(api.buscar(id));
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    public Optional<InstalacionExterno> buscarInstalacion(Long id) {
        try {
            return Optional.ofNullable(api.buscarInstalacion(id));
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    public List<ComunaExterno> comunas() {
        try {
            return sinNulos(api.comunas());
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    public List<InstalacionExterno> instalaciones(Long clienteId) {
        try {
            return sinNulos(api.instalaciones(clienteId));
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    public List<EquipoExterno> equipos(Long clienteId) {
        try {
            return sinNulos(api.equipos(clienteId));
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    public InstalacionExterno crearInstalacion(InstalacionNueva datos) {
        try {
            return api.crearInstalacion(datos);
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    public EquipoExterno crearEquipo(EquipoNuevo datos) {
        try {
            return api.crearEquipo(datos);
        } catch (FeignException e) {
            throw noDisponible();
        }
    }

    private static <T> List<T> sinNulos(List<T> lista) {
        return lista == null ? List.of() : lista;
    }

    private ResponseStatusException noDisponible() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo consultar el servicio de equipos");
    }
}
