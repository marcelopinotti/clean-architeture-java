package com.marcelo.vigia.core.usecase.servico;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.gateway.ServicoGateway;

import java.util.Objects;

public class SalvarServicoUseCase {

    private final ServicoGateway gateway;

    public SalvarServicoUseCase(ServicoGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway);
    }

    public Servico executar(Servico servico) {
        Objects.requireNonNull(servico, "servico é obrigatório");
        return gateway.salvar(servico);
    }
}
