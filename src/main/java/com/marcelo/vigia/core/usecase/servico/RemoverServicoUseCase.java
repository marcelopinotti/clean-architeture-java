package com.marcelo.vigia.core.usecase.servico;

import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;
import com.marcelo.vigia.core.gateway.ServicoGateway;

import java.util.Objects;
import java.util.UUID;

public class RemoverServicoUseCase {

    private final ServicoGateway gateway;

    public RemoverServicoUseCase(ServicoGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway);
    }

    public void executar(UUID id) {
        Objects.requireNonNull(id, "id é obrigatório");
        if (gateway.buscarPorId(id).isEmpty()) throw new ServicoNaoEncontradoException(id);
        gateway.remover(id);
    }
}
