package com.induztek.reportes.client;

import com.induztek.reportes.dto.EquipoExterno;
import com.induztek.reportes.dto.InstalacionExterno;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class EquiposCliente extends ClienteRemoto {

    private final EquiposFeign api;

    public EquiposCliente(EquiposFeign api) {
        super("equipos");
        this.api = api;
    }

    public Optional<EquipoExterno> obtener(Long id, Long clienteId) {
        return consultar(() -> api.obtener(id, clienteId));
    }

    public List<EquipoExterno> listar(Long clienteId) {
        return consultarLista(() -> api.listar(clienteId));
    }

    public List<InstalacionExterno> instalaciones(Long clienteId) {
        return consultarLista(() -> api.instalaciones(clienteId));
    }
}
