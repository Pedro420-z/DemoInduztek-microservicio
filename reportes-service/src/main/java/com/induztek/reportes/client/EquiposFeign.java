package com.induztek.reportes.client;

import com.induztek.reportes.dto.EquipoExterno;
import com.induztek.reportes.dto.InstalacionExterno;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// Cliente Feign: el servicio se busca por su nombre en Eureka, sin URL fija.
// Los parámetros opcionales que llegan en null no se envían.
@FeignClient(name = "equipos-service")
public interface EquiposFeign {

    @GetMapping("/api/equipos/{id}")
    EquipoExterno obtener(@PathVariable("id") Long id,
                          @RequestParam(value = "clienteId", required = false) Long clienteId);

    @GetMapping("/api/equipos")
    List<EquipoExterno> listar(@RequestParam(value = "clienteId", required = false) Long clienteId);

    @GetMapping("/api/instalaciones")
    List<InstalacionExterno> instalaciones(@RequestParam(value = "clienteId", required = false) Long clienteId);
}
