package com.induztek.reportes.client;

import com.induztek.reportes.dto.ProtocoloExterno;
import com.induztek.reportes.dto.VisitaExterno;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

// Cliente Feign: el servicio se busca por su nombre en Eureka, sin URL fija.
// Los parámetros opcionales que llegan en null no se envían.
@FeignClient(name = "protocolos-service")
public interface ProtocolosFeign {

    @GetMapping("/api/protocolos")
    List<ProtocoloExterno> protocolos(@RequestParam(value = "equipoId", required = false) Long equipoId,
                                      @RequestParam(value = "visitaId", required = false) Long visitaId,
                                      @RequestParam(value = "estado", required = false) String estado,
                                      @RequestParam(value = "atrasados", required = false) Boolean atrasados);

    @GetMapping("/api/visitas")
    List<VisitaExterno> visitas(@RequestParam(value = "instalacionId", required = false) Long instalacionId,
                                @RequestParam(value = "cerrada", required = false) Boolean cerrada);
}
