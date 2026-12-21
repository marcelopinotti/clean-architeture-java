package com.marcelo.vigia.core.usecase.verificacao;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.entities.ResultadoHttp;
import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.enums.Status;
import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;
import com.marcelo.vigia.core.gateway.IncidenteGateway;
import com.marcelo.vigia.core.gateway.ServicoGateway;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import com.marcelo.vigia.core.gateway.VerificadorHttp;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;


public class VerificarServicoUseCase {

    private final ServicoGateway servicoGateway;
    private final VerificacaoGateway verificacaoGateway;
    private final IncidenteGateway incidenteGateway;
    private final VerificadorHttp verificadorHttp;
    private final Clock clock;

    public VerificarServicoUseCase(ServicoGateway servicoGateway, VerificacaoGateway verificacaoGateway,
                                   IncidenteGateway incidenteGateway, VerificadorHttp verificadorHttp) {
        this(servicoGateway, verificacaoGateway, incidenteGateway, verificadorHttp, Clock.systemUTC());
    }

    /**
     * Construtor alternativo para injetar um relógio, especialmente útil
     * em testes que precisam controlar o horário sem depender da hora real.
     */
    public VerificarServicoUseCase(
            ServicoGateway servicoGateway,
            VerificacaoGateway verificacaoGateway,
            IncidenteGateway incidenteGateway,
            VerificadorHttp verificadorHttp,
            Clock clock
    ) {
        this.servicoGateway = Objects.requireNonNull(servicoGateway);
        this.verificacaoGateway = Objects.requireNonNull(verificacaoGateway);
        this.incidenteGateway = Objects.requireNonNull(incidenteGateway);
        this.verificadorHttp = Objects.requireNonNull(verificadorHttp);
        this.clock = Objects.requireNonNull(clock);
    }

    public Verificacao executar(UUID servicoId) {
        Objects.requireNonNull(servicoId, "servicoId é obrigatório");
        Servico servico = servicoGateway.buscarPorId(servicoId)
                .orElseThrow(() -> new ServicoNaoEncontradoException(servicoId));

        ResultadoHttp resultado = verificadorHttp.verificar(servico.url());
        Instant agora = Instant.now(clock);
        Verificacao verificacao = verificacaoGateway.salvar(new Verificacao(
                UUID.randomUUID(),
                servico.id(),
                agora,
                resultado.sucesso(),
                resultado.tempoRespostaMs()
        ));
        atualizarIncidente(servico.id(), resultado.sucesso(), agora);
        return verificacao;
    }

    // Falhou sem incidente ativo: abre. Falhou de novo com ABERTO: escala.
    // Voltou a responder: resolve.
    private void atualizarIncidente(UUID servicoId, boolean sucesso, Instant agora) {
        Optional<Incidente> ativo = incidenteGateway.buscarAtivoPorServico(servicoId);
        if (sucesso) {
            ativo.ifPresent(incidente -> {
                incidente.resolver(agora);
                incidenteGateway.atualizar(incidente);
            });
        } else if (ativo.isEmpty()) {
            incidenteGateway.salvar(new Incidente(null, servicoId, agora, Status.ABERTO, null));
        } else if (ativo.get().getStatus() == Status.ABERTO) {
            ativo.get().escalar();
            incidenteGateway.atualizar(ativo.get());
        }
    }
}
