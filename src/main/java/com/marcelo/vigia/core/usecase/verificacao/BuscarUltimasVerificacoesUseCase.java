package com.marcelo.vigia.core.usecase.verificacao;

import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import com.marcelo.vigia.core.exceptions.QuantidadeInvalidaException;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class BuscarUltimasVerificacoesUseCase {


    private final VerificacaoGateway verificacaoGateway;

    public BuscarUltimasVerificacoesUseCase(VerificacaoGateway verificacaoGateway) {
        this.verificacaoGateway = Objects.requireNonNull(verificacaoGateway);

    }


    public List<Verificacao> executar(UUID servicoId, int quantidade) {
        Objects.requireNonNull(servicoId, "servicoId é obrigatório");
        if (quantidade <= 0) {
            throw new QuantidadeInvalidaException(quantidade);
        }
        return verificacaoGateway.buscarUltimas(servicoId, quantidade);

    }

}
