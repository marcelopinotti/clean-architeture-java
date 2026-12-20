package com.marcelo.vigia.core.usecase.verificacao;

import com.marcelo.vigia.core.entities.ResultadoHttp;
import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.gateway.ServicoGateway;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import com.marcelo.vigia.core.gateway.VerificadorHttp;
import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;


public class VerificarServicoUseCase {


    private final ServicoGateway servicoGateway;
    private final VerificacaoGateway verificacaoGateway;
    private final VerificadorHttp verificadorHttp;
    private final Clock clock;


    public VerificarServicoUseCase(ServicoGateway servicoGateway, VerificacaoGateway verificacaoGateway,
            VerificadorHttp verificadorHttp
    ) {
        this(servicoGateway, verificacaoGateway, verificadorHttp, Clock.systemUTC());
    }

    /**
     * Construtor alternativo para injetar um relógio, especialmente útil
     * em testes que precisam controlar o horário sem depender da hora real.
     */
    public VerificarServicoUseCase(
            ServicoGateway servicoGateway,
            VerificacaoGateway verificacaoGateway,
            VerificadorHttp verificadorHttp,
            Clock clock
    ) {
        this.servicoGateway = Objects.requireNonNull(servicoGateway);
        this.verificacaoGateway = Objects.requireNonNull(verificacaoGateway);
        this.verificadorHttp = Objects.requireNonNull(verificadorHttp);
        this.clock = Objects.requireNonNull(clock);
    }


    public Verificacao executar(UUID servicoId) {
        Objects.requireNonNull(servicoId, "servicoId é obrigatório");
        Servico servico = servicoGateway.buscarPorId(servicoId)
                .orElseThrow(() -> new ServicoNaoEncontradoException(servicoId));

        ResultadoHttp resultado = verificadorHttp.verificar(servico.url());
        Verificacao verificacao = new Verificacao(
                UUID.randomUUID(),
                servico.id(),
                Instant.now(clock),
                resultado.sucesso(),
                resultado.tempoRespostaMs()
        );
        return verificacaoGateway.salvar(verificacao);
    }
}
