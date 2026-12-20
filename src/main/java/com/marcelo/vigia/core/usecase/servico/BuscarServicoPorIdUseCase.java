package com.marcelo.vigia.core.usecase.servico;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.gateway.ServicoGateway;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class BuscarServicoPorIdUseCase {

    private final ServicoGateway servicoGateway;

    public BuscarServicoPorIdUseCase(ServicoGateway servicoGateway) {
        this.servicoGateway = Objects.requireNonNull(servicoGateway);
    }

    public Optional<Servico> executar(UUID servicoId) {
        Objects.requireNonNull(servicoId, "servicoId é obrigatório");
        return servicoGateway.buscarPorId(servicoId);
    }
}
