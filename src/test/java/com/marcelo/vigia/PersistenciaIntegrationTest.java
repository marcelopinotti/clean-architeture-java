package com.marcelo.vigia;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.enums.Status;
import com.marcelo.vigia.core.gateway.IncidenteGateway;
import com.marcelo.vigia.core.gateway.ServicoGateway;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Roda contra o MariaDB do Testcontainers, com as migrações Flyway de verdade.
// Os serviços são criados pausados para o scheduler não mexer nos dados durante o teste.
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class PersistenciaIntegrationTest {

    private static final Instant T0 = Instant.parse("2026-01-02T03:04:05Z");

    @Autowired ServicoGateway servicos;
    @Autowired VerificacaoGateway verificacoes;
    @Autowired IncidenteGateway incidentes;

    @Test
    void buscarUltimasRespeitaQuantidadeEOrdem() {
        Servico servico = criarServicoPausado();
        for (int i = 0; i < 5; i++) {
            verificacoes.salvar(new Verificacao(UUID.randomUUID(), servico.id(), T0.plusSeconds(i), true, i));
        }

        List<Verificacao> ultimas = verificacoes.buscarUltimas(servico.id(), 2);

        assertEquals(List.of(T0.plusSeconds(4), T0.plusSeconds(3)), ultimas.stream().map(Verificacao::momento).toList());
    }

    @Test
    void pausarPersisteFlagAtivo() {
        Servico servico = criarServicoPausado();

        assertFalse(servicos.buscarPorId(servico.id()).orElseThrow().ativo());
        assertTrue(servicos.salvar(servico.comAtivo(true)).ativo());
        assertTrue(servicos.buscarPorId(servico.id()).orElseThrow().ativo());
        servicos.salvar(servico); // volta a pausar
    }

    @Test
    void removerApagaServicoVerificacoesEIncidentes() {
        Servico servico = criarServicoPausado();
        verificacoes.salvar(new Verificacao(UUID.randomUUID(), servico.id(), T0, false, 1));
        Incidente incidente = incidentes.salvar(new Incidente(null, servico.id(), T0, Status.ABERTO, null));

        servicos.remover(servico.id());

        assertTrue(servicos.buscarPorId(servico.id()).isEmpty());
        assertTrue(verificacoes.buscarUltimas(servico.id(), 10).isEmpty());
        assertTrue(incidentes.buscarPorId(incidente.getId()).isEmpty());
    }

    private Servico criarServicoPausado() {
        return servicos.salvar(new Servico(null, "Teste", "http://localhost:1", 10, false));
    }
}
