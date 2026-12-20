package com.marcelo.vigia.core.usecase.servico;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.gateway.ServicoGateway;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicoUseCasesTest {

    private static final UUID SERVICO_ID = UUID.fromString("04f7d6a5-7268-42be-a4a6-ff9474f30923");
    private static final Servico SERVICO = new Servico(
            SERVICO_ID,
            "API de exemplo",
            "https://api.exemplo.com/health",
            30
    );

    private final GatewayFake gateway = new GatewayFake();

    @Test
    void salvarServicoDelegaAoGatewayERetornaServicoSalvo() {
        Servico resultado = new SalvarServicoUseCase(gateway).executar(SERVICO);

        assertEquals(SERVICO, resultado);
        assertEquals(SERVICO, gateway.servicoSalvo);
        assertEquals(1, gateway.chamadasSalvar);
    }

    @Test
    void listarServicosRetornaResultadoDoGateway() {
        gateway.servicos = List.of(SERVICO);

        List<Servico> resultado = new ListarServicosUseCase(gateway).executar();

        assertEquals(List.of(SERVICO), resultado);
        assertEquals(1, gateway.chamadasListar);
    }

    @Test
    void buscarServicoPorIdRetornaServicoEncontrado() {
        gateway.servicoEncontrado = Optional.of(SERVICO);

        Optional<Servico> resultado = new BuscarServicoPorIdUseCase(gateway).executar(SERVICO_ID);

        assertEquals(Optional.of(SERVICO), resultado);
        assertEquals(SERVICO_ID, gateway.ultimoIdBuscado);
    }

    @Test
    void buscarServicoPorIdRetornaVazioQuandoNaoEncontrado() {
        Optional<Servico> resultado = new BuscarServicoPorIdUseCase(gateway).executar(SERVICO_ID);

        assertEquals(Optional.empty(), resultado);
        assertEquals(SERVICO_ID, gateway.ultimoIdBuscado);
    }

    @Test
    void buscarServicoPorIdRejeitaIdNulo() {
        assertThrows(NullPointerException.class,
                () -> new BuscarServicoPorIdUseCase(gateway).executar(null));

        assertEquals(0, gateway.chamadasBuscar);
    }

    private static class GatewayFake implements ServicoGateway {
        private Servico servicoSalvo;
        private Optional<Servico> servicoEncontrado = Optional.empty();
        private List<Servico> servicos = List.of();
        private UUID ultimoIdBuscado;
        private int chamadasSalvar;
        private int chamadasBuscar;
        private int chamadasListar;

        @Override
        public Servico salvar(Servico servico) {
            chamadasSalvar++;
            servicoSalvo = servico;
            return servico;
        }

        @Override
        public Optional<Servico> buscarPorId(UUID id) {
            chamadasBuscar++;
            ultimoIdBuscado = id;
            return servicoEncontrado;
        }

        @Override
        public List<Servico> listarTodos() {
            chamadasListar++;
            return servicos;
        }
    }
}
