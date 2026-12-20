package com.marcelo.vigia.core.usecase.servico;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.gateway.ServicoGateway;

import java.util.List;
import java.util.Objects;

public class ListarServicosUseCase {

    private final ServicoGateway servicoGateway;

    public ListarServicosUseCase(ServicoGateway servicoGateway) {
        this.servicoGateway = Objects.requireNonNull(servicoGateway);
    }

    public List<Servico> executar() {
        return servicoGateway.listarTodos();
    }
}
