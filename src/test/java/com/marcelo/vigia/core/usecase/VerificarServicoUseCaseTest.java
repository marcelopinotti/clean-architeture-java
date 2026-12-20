package com.marcelo.vigia.core.usecase;

import com.marcelo.vigia.core.entities.ResultadoHttp;
import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.gateway.ServicoGateway;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import com.marcelo.vigia.core.gateway.VerificadorHttp;
import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;
import com.marcelo.vigia.core.usecase.verificacao.VerificarServicoUseCase;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VerificarServicoUseCaseTest {

    private static final UUID SERVICO_ID = UUID.fromString("04f7d6a5-7268-42be-a4a6-ff9474f30923");
    private static final Instant MOMENTO = Instant.parse("2026-01-02T03:04:05Z");
    private static final List<Instant> MOMENTOS = java.util.stream.IntStream.range(0, 10)
            .mapToObj(MOMENTO::plusSeconds)
            .toList();
    private static final Servico SERVICO = new Servico(
            SERVICO_ID,
            "API de exemplo",
            "https://api.exemplo.com/health",
            30
    );

    private final Map<UUID, Servico> servicos = new HashMap<>();
    private final List<Verificacao> verificacoesSalvas = new ArrayList<>();
    private final List<String> urlsVerificadas = new ArrayList<>();
    private ResultadoHttp resultadoHttp = new ResultadoHttp(true, 125);

    @Test
    void verificaServicoEArmazenaResultado() {
        servicos.put(SERVICO_ID, SERVICO);

        Verificacao verificacao = criarCasoDeUso().executar(SERVICO_ID);

        assertEquals(SERVICO.url(), urlsVerificadas.getFirst());
        assertEquals(1, verificacoesSalvas.size());
        assertEquals(verificacoesSalvas.getFirst(), verificacao);
        assertNotNull(verificacao.id());
        assertEquals(SERVICO_ID, verificacao.servicoId());
        assertEquals(MOMENTO, verificacao.momento());
        assertTrue(verificacao.sucesso());
        assertEquals(125, verificacao.tempoRespostaMs());
    }

    @Test
    void registraDezVerificacoesComInstantesDiferentes() {
        servicos.put(SERVICO_ID, SERVICO);

        for (Instant momento : MOMENTOS) {
            criarCasoDeUso(momento).executar(SERVICO_ID);
        }

        List<Instant> momentosSalvos = verificacoesSalvas.stream()
                .map(Verificacao::momento)
                .toList();

        assertEquals(MOMENTOS, momentosSalvos);
        assertEquals(10, momentosSalvos.stream().distinct().count());
    }

    @Test
    void armazenaVerificacaoMesmoQuandoServicoFalha() {
        servicos.put(SERVICO_ID, SERVICO);
        resultadoHttp = new ResultadoHttp(false, 2_000);

        Verificacao verificacao = criarCasoDeUso().executar(SERVICO_ID);

        assertFalse(verificacao.sucesso());
        assertEquals(2_000, verificacao.tempoRespostaMs());
        assertEquals(1, verificacoesSalvas.size());
    }

    @Test
    void servicoInexistenteNaoExecutaChamadaHttpNemSalvaVerificacao() {
        assertThrows(ServicoNaoEncontradoException.class,
                () -> criarCasoDeUso().executar(SERVICO_ID));

        assertTrue(urlsVerificadas.isEmpty());
        assertTrue(verificacoesSalvas.isEmpty());
    }

    private VerificarServicoUseCase criarCasoDeUso() {
        return criarCasoDeUso(MOMENTO);
    }

    private VerificarServicoUseCase criarCasoDeUso(Instant momento) {
        ServicoGateway servicoGateway = new ServicoGateway() {
            @Override
            public Servico salvar(Servico servico) {
                servicos.put(servico.id(), servico);
                return servico;
            }

            @Override
            public Optional<Servico> buscarPorId(UUID id) {
                return Optional.ofNullable(servicos.get(id));
            }

            @Override
            public List<Servico> listarTodos() {
                return List.copyOf(servicos.values());
            }
        };

        VerificacaoGateway verificacaoGateway = new VerificacaoGateway() {
            @Override
            public Verificacao salvar(Verificacao verificacao) {
                verificacoesSalvas.add(verificacao);
                return verificacao;
            }

            @Override
            public List<Verificacao> buscarUltimas(UUID servicoId, int quantidade) {
                return verificacoesSalvas.stream()
                        .filter(verificacao -> verificacao.servicoId().equals(servicoId))
                        .limit(quantidade)
                        .toList();
            }
        };

        VerificadorHttp verificadorHttp = url -> {
            urlsVerificadas.add(url);
            return resultadoHttp;
        };

        return new VerificarServicoUseCase(
                servicoGateway,
                verificacaoGateway,
                verificadorHttp,
                Clock.fixed(momento, ZoneOffset.UTC)
        );
    }
}
