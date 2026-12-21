package com.marcelo.vigia.core.usecase.servico;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;
import com.marcelo.vigia.core.gateway.ServicoGateway;

import java.util.Objects;
import java.util.UUID;

public class AtualizarServicoUseCase {

    private final ServicoGateway gateway;

    public AtualizarServicoUseCase(ServicoGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway);
    }

    // Troca nome, url e intervalo; mantém se o serviço está ativo ou pausado
    public Servico executar(UUID id, String nome, String url, int intervaloSegundos) {
        Objects.requireNonNull(id, "id é obrigatório");
        Servico atual = gateway.buscarPorId(id).orElseThrow(() -> new ServicoNaoEncontradoException(id));
        return gateway.salvar(new Servico(id, nome, url, intervaloSegundos, atual.ativo()));
    }
}
