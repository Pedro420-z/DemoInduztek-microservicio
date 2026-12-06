package com.induztek.protocolos.client;

import com.induztek.protocolos.dto.ComunaExterno;
import com.induztek.protocolos.dto.EquipoExterno;
import com.induztek.protocolos.dto.EquipoNuevo;
import com.induztek.protocolos.dto.InstalacionExterno;
import com.induztek.protocolos.dto.InstalacionNueva;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// Cliente Feign: el servicio se busca por su nombre en Eureka, sin URL fija.
@FeignClient(name = "equipos-service")
public interface EquiposFeign {

    @GetMapping("/api/equipos/{id}")
    EquipoExterno buscar(@PathVariable("id") Long id);

    @GetMapping("/api/instalaciones/{id}")
    InstalacionExterno buscarInstalacion(@PathVariable("id") Long id);

    @GetMapping("/api/comunas")
    List<ComunaExterno> comunas();

    @GetMapping("/api/instalaciones")
    List<InstalacionExterno> instalaciones(@RequestParam("clienteId") Long clienteId);

    @GetMapping("/api/equipos")
    List<EquipoExterno> equipos(@RequestParam("clienteId") Long clienteId);

    @PostMapping("/api/instalaciones")
    InstalacionExterno crearInstalacion(@RequestBody InstalacionNueva datos);

    @PostMapping("/api/equipos")
    EquipoExterno crearEquipo(@RequestBody EquipoNuevo datos);
}