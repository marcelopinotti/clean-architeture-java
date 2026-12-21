package com.marcelo.vigia.core.usecase.servico;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;
import com.marcelo.vigia.core.gateway.ServicoGateway;

import java.util.Objects;
import java.util.UUID;

// Pausar (ativo = false) ou retomar (ativo = true) o monitoramento automático
public class AlterarAtivoServicoUseCase {

    private final ServicoGateway gateway;

    public AlterarAtivoServicoUseCase(ServicoGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway);
    }

    public Servico executar(UUID id, boolean ativo) {
        Objects.requireNonNull(id, "id é obrigatório");
        Servico atual = gateway.buscarPorId(id).orElseThrow(() -> new ServicoNaoEncontradoException(id));
        return gateway.salvar(atual.comAtivo(ativo));
    }
}
