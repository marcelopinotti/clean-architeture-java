package com.marcelo.vigia.core.usecase;

import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import com.marcelo.vigia.core.exceptions.QuantidadeInvalidaException;
import com.marcelo.vigia.core.usecase.verificacao.BuscarUltimasVerificacoesUseCase;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BuscarUltimasVerificacoesUseCaseTest {

    private static final UUID SERVICO_ID = UUID.fromString("04f7d6a5-7268-42be-a4a6-ff9474f30923");
    private static final int QUANTIDADE = 2;

    private final GatewayFake gateway = new GatewayFake();
    private final BuscarUltimasVerificacoesUseCase buscarUltimas =
            new BuscarUltimasVerificacoesUseCase(gateway);

    @Test
    void retornaVerificacoesERepasseParametrosAoGateway() {
        List<Verificacao> esperadas = List.of(
                new Verificacao(
                        UUID.fromString("10000000-0000-0000-0000-000000000001"),
                        SERVICO_ID,
                        Instant.parse("2026-01-02T03:04:05Z"),
                        true,
                        125
                ),
                new Verificacao(
                        UUID.fromString("10000000-0000-0000-0000-000000000002"),
                        SERVICO_ID,
                        Instant.parse("2026-01-02T03:05:05Z"),
                        false,
                        2_000
                )
        );
        gateway.resultado = esperadas;

        List<Verificacao> resultado = buscarUltimas.executar(SERVICO_ID, QUANTIDADE);

        assertEquals(esperadas, resultado);
        assertEquals(SERVICO_ID, gateway.servicoIdRecebido);
        assertEquals(QUANTIDADE, gateway.quantidadeRecebida);
        assertEquals(1, gateway.chamadas);
    }

    @Test
    void retornaListaVaziaQuandoGatewayNaoEncontraVerificacoes() {
        List<Verificacao> resultado = buscarUltimas.executar(SERVICO_ID, QUANTIDADE);

        assertEquals(List.of(), resultado);
        assertEquals(1, gateway.chamadas);
    }

    @Test
    void rejeitaServicoNuloSemConsultarGateway() {
        assertThrows(NullPointerException.class,
                () -> buscarUltimas.executar(null, QUANTIDADE));

        assertEquals(0, gateway.chamadas);
    }

    @Test
    void rejeitaQuantidadeZeroOuNegativaSemConsultarGateway() {
        QuantidadeInvalidaException quantidadeZero = assertThrows(
                QuantidadeInvalidaException.class,
                () -> buscarUltimas.executar(SERVICO_ID, 0)
        );
        QuantidadeInvalidaException quantidadeNegativa = assertThrows(
                QuantidadeInvalidaException.class,
                () -> buscarUltimas.executar(SERVICO_ID, -1)
        );

        assertEquals("Quantidade inválida: 0", quantidadeZero.getMessage());
        assertEquals("Quantidade inválida: -1", quantidadeNegativa.getMessage());
        assertEquals(0, gateway.chamadas);
    }

    private static class GatewayFake implements VerificacaoGateway {
        private List<Verificacao> resultado = List.of();
        private UUID servicoIdRecebido;
        private int quantidadeRecebida;
        private int chamadas;

        @Override
        public Verificacao salvar(Verificacao verificacao) {
            throw new UnsupportedOperationException("Este teste não salva verificações");
        }

        @Override
        public List<Verificacao> buscarUltimas(UUID servicoId, int quantidade) {
            chamadas++;
            servicoIdRecebido = servicoId;
            quantidadeRecebida = quantidade;
            return new ArrayList<>(resultado);
        }

        @Override
        public Verificacao buscarPorId(UUID id) {
            throw new UnsupportedOperationException("Este teste não busca verificações por ID");
        }
    }
}
