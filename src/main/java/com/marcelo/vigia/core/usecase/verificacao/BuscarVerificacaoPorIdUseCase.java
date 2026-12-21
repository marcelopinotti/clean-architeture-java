package com.marcelo.vigia.core.usecase.verificacao;


import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;

import java.util.UUID;

public class BuscarVerificacaoPorIdUseCase {

    private final VerificacaoGateway verificacaoGateway;

    public BuscarVerificacaoPorIdUseCase(VerificacaoGateway verificacaoGateway) {
        this.verificacaoGateway = verificacaoGateway;
    }

    public Verificacao executar(UUID id) {
        return verificacaoGateway.buscarPorId(id);
    }
}
