package com.marcelo.vigia.core.usecase.incidente;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.enums.Status;
import com.marcelo.vigia.core.gateway.IncidenteGateway;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidenteUseCasesTest {

    private static final UUID INCIDENTE_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID SERVICO_ID = UUID.fromString("04f7d6a5-7268-42be-a4a6-ff9474f30923");
    private static final Incidente INCIDENTE = new Incidente(
            INCIDENTE_ID,
            SERVICO_ID,
            Instant.parse("2026-01-02T03:04:05Z"),
            Status.ABERTO,
            null
    );

    private final GatewayFake gateway = new GatewayFake();

    @Test
    void buscarIncidentePorIdRetornaIncidenteEncontrado() {
        gateway.incidenteEncontrado = Optional.of(INCIDENTE);

        Optional<Incidente> resultado = new BuscarIncidentePorIdUseCase(gateway).executar(INCIDENTE_ID);

        assertEquals(Optional.of(INCIDENTE), resultado);
        assertEquals(INCIDENTE_ID, gateway.ultimoIdBuscado);
    }

    @Test
    void buscarIncidentePorIdRetornaVazioQuandoNaoEncontrado() {
        Optional<Incidente> resultado = new BuscarIncidentePorIdUseCase(gateway).executar(INCIDENTE_ID);

        assertEquals(Optional.empty(), resultado);
        assertEquals(INCIDENTE_ID, gateway.ultimoIdBuscado);
    }

    @Test
    void buscarIncidenteAtivoPorServicoRetornaIncidenteEncontrado() {
        gateway.incidenteAtivo = Optional.of(INCIDENTE);

        Optional<Incidente> resultado = new BuscarIncidenteAtivoPorServicoUseCase(gateway).executar(SERVICO_ID);

        assertEquals(Optional.of(INCIDENTE), resultado);
        assertEquals(SERVICO_ID, gateway.servicoBuscado);
    }

    @Test
    void buscarIncidenteAtivoPorServicoRetornaVazioQuandoNaoExisteIncidenteAtivo() {
        Optional<Incidente> resultado = new BuscarIncidenteAtivoPorServicoUseCase(gateway).executar(SERVICO_ID);

        assertEquals(Optional.empty(), resultado);
        assertEquals(SERVICO_ID, gateway.servicoBuscado);
    }

    @Test
    void atualizarIncidenteResolveERegistraHorario() {
        Instant resolvidoEm = Instant.parse("2026-02-03T04:05:06Z");
        Incidente incidente = new Incidente(
                INCIDENTE_ID,
                SERVICO_ID,
                INCIDENTE.getAbertoEm(),
                Status.ABERTO,
                null
        );
        gateway.incidenteEncontrado = Optional.of(incidente);
        AtualizarIncidenteUseCase useCase = new AtualizarIncidenteUseCase(
                gateway,
                Clock.fixed(resolvidoEm, ZoneOffset.UTC)
        );

        Incidente resultado = useCase.executar(INCIDENTE_ID).orElseThrow();

        assertEquals(Status.RESOLVIDO, resultado.getStatus());
        assertEquals(resolvidoEm, resultado.getResolvidoEm());
        assertEquals(incidente, gateway.incidenteAtualizado);
    }

    @Test
    void atualizarIncidenteRetornaVazioQuandoNaoEncontrado() {
        Optional<Incidente> resultado = new AtualizarIncidenteUseCase(gateway).executar(INCIDENTE_ID);

        assertEquals(Optional.empty(), resultado);
        assertEquals(0, gateway.chamadasAtualizar);
    }

    @Test
    void atualizarIncidenteResolvidoNaoAlteraHorarioNemPersisteNovamente() {
        Instant resolvidoEm = Instant.parse("2026-01-03T04:05:06Z");
        Incidente incidente = new Incidente(
                INCIDENTE_ID,
                SERVICO_ID,
                INCIDENTE.getAbertoEm(),
                Status.RESOLVIDO,
                resolvidoEm
        );
        gateway.incidenteEncontrado = Optional.of(incidente);

        Incidente resultado = new AtualizarIncidenteUseCase(gateway).executar(INCIDENTE_ID).orElseThrow();

        assertEquals(Status.RESOLVIDO, resultado.getStatus());
        assertEquals(resolvidoEm, resultado.getResolvidoEm());
        assertEquals(0, gateway.chamadasAtualizar);
    }

    @Test
    void reconhecerIncidenteAbertoMudaStatus() {
        Incidente incidente = new Incidente(INCIDENTE_ID, SERVICO_ID, INCIDENTE.getAbertoEm(), Status.ESCALADO, null);
        gateway.incidenteEncontrado = Optional.of(incidente);

        Incidente resultado = new ReconhecerIncidenteUseCase(gateway).executar(INCIDENTE_ID).orElseThrow();

        assertEquals(Status.RECONHECIDO, resultado.getStatus());
        assertEquals(1, gateway.chamadasAtualizar);
    }

    @Test
    void reconhecerIncidenteResolvidoLancaExcecaoSemPersistir() {
        Incidente incidente = new Incidente(INCIDENTE_ID, SERVICO_ID, INCIDENTE.getAbertoEm(), Status.RESOLVIDO,
                Instant.parse("2026-01-03T00:00:00Z"));
        gateway.incidenteEncontrado = Optional.of(incidente);

        assertThrows(IllegalStateException.class,
                () -> new ReconhecerIncidenteUseCase(gateway).executar(INCIDENTE_ID));
        assertEquals(0, gateway.chamadasAtualizar);
    }

    @Test
    void consultasRejeitamIdentificadoresNulos() {
        assertThrows(NullPointerException.class,
                () -> new BuscarIncidentePorIdUseCase(gateway).executar(null));
        assertThrows(NullPointerException.class,
                () -> new BuscarIncidenteAtivoPorServicoUseCase(gateway).executar(null));
        assertThrows(NullPointerException.class,
                () -> new AtualizarIncidenteUseCase(gateway).executar(null));

        assertEquals(0, gateway.chamadasBuscarPorId);
        assertEquals(0, gateway.chamadasBuscarAtivo);
    }

    private static class GatewayFake implements IncidenteGateway {
        private Optional<Incidente> incidenteEncontrado = Optional.empty();
        private Optional<Incidente> incidenteAtivo = Optional.empty();
        private Incidente incidenteAtualizado;
        private UUID ultimoIdBuscado;
        private UUID servicoBuscado;
        private int chamadasBuscarPorId;
        private int chamadasBuscarAtivo;
        private int chamadasAtualizar;

        @Override
        public Incidente salvar(Incidente incidente) {
            throw new UnsupportedOperationException("Este teste não salva incidentes");
        }

        @Override
        public Optional<Incidente> buscarPorId(UUID id) {
            chamadasBuscarPorId++;
            ultimoIdBuscado = id;
            return incidenteEncontrado;
        }

        @Override
        public Optional<Incidente> buscarAtivoPorServico(UUID servicoId) {
            chamadasBuscarAtivo++;
            servicoBuscado = servicoId;
            return incidenteAtivo;
        }

        @Override
        public List<Incidente> buscarPorServico(UUID servicoId) {
            return List.of();
        }

        @Override
        public Incidente atualizar(Incidente incidente) {
            chamadasAtualizar++;
            incidenteAtualizado = incidente;
            return incidente;
        }
    }
}
