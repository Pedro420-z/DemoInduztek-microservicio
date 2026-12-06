package com.induztek.reportes.client;

import com.induztek.reportes.dto.ProtocoloExterno;
import com.induztek.reportes.dto.VisitaExterno;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProtocolosCliente extends ClienteRemoto {

    private final ProtocolosFeign api;

    public ProtocolosCliente(ProtocolosFeign api) {
        super("protocolos");
        this.api = api;
    }

    public List<ProtocoloExterno> protocolos(Long equipoId, Long visitaId, String estado, Boolean atrasados) {
        return consultarLista(() -> api.protocolos(equipoId, visitaId, estado, atrasados));
    }

    public List<VisitaExterno> visitas(Long instalacionId, Boolean cerrada) {
        return consultarLista(() -> api.visitas(instalacionId, cerrada));
    }
}
