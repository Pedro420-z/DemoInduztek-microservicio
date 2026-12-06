package com.induztek.reportes.client;

import com.induztek.reportes.dto.UsuarioExterno;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UsuariosCliente extends ClienteRemoto {

    private final UsuariosFeign api;

    public UsuariosCliente(UsuariosFeign api) {
        super("usuarios");
        this.api = api;
    }

    public Optional<UsuarioExterno> buscar(Long id) {
        return consultar(() -> api.buscar(id));
    }
}
