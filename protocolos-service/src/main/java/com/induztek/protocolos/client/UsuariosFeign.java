package com.induztek.protocolos.client;

import com.induztek.protocolos.dto.UsuarioExterno;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// Cliente Feign: el servicio se busca por su nombre en Eureka, sin URL fija.
@FeignClient(name = "usuarios-service")
public interface UsuariosFeign {

    @GetMapping("/api/usuarios/{id}")
    UsuarioExterno buscar(@PathVariable("id") Long id);

    @GetMapping("/api/usuarios")
    List<UsuarioExterno> listar();
}