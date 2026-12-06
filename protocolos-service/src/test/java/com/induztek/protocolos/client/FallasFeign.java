package com.induztek.protocolos.client;

import feign.FeignException;
import feign.Request;
import feign.RetryableException;

import java.nio.charset.StandardCharsets;
import java.util.Map;

// Excepciones que lanza Feign en cada caso, para simularlas en los tests.
final class FallasFeign {

    private static final Request PEDIDO =
            Request.create(Request.HttpMethod.GET, "/api", Map.of(), null, StandardCharsets.UTF_8, null);

    private FallasFeign() {
    }

    // El otro servicio responde 404.
    static FeignException noEncontrado() {
        return new FeignException.NotFound("No existe", PEDIDO, null, null);
    }

    // El otro servicio responde 500.
    static FeignException errorServidor() {
        return new FeignException.InternalServerError("Error interno", PEDIDO, null, null);
    }

    // Eureka no tiene ninguna instancia registrada con ese nombre.
    static FeignException sinInstancias() {
        return new FeignException.ServiceUnavailable("Sin instancias disponibles", PEDIDO, null, null);
    }

    // El otro servicio no responde (conexión rechazada o tiempo agotado).
    static FeignException sinConexion() {
        return new RetryableException(-1, "Connection refused", Request.HttpMethod.GET, (Long) null, PEDIDO);
    }
}