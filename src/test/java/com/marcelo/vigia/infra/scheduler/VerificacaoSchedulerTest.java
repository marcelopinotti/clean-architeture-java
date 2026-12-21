package com.marcelo.vigia.infra.scheduler;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.usecase.servico.ListarServicosUseCase;
import com.marcelo.vigia.core.usecase.verificacao.BuscarUltimasVerificacoesUseCase;
import com.marcelo.vigia.core.usecase.verificacao.VerificarServicoUseCase;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VerificacaoSchedulerTest {

    private static final Instant AGORA = Instant.parse("2026-01-02T03:04:05Z");

    private final ListarServicosUseCase listar = mock(ListarServicosUseCase.class);
    private final VerificarServicoUseCase verificar = mock(VerificarServicoUseCase.class);
    private final BuscarUltimasVerificacoesUseCase ultimas = mock(BuscarUltimasVerificacoesUseCase.class);
    private final VerificacaoScheduler scheduler =
            new VerificacaoScheduler(listar, verificar, ultimas, Clock.fixed(AGORA, ZoneOffset.UTC));

    private final Servico nuncaVerificado = servico(true);
    private final Servico verificadoAgoraPouco = servico(true);
    private final Servico intervaloVencido = servico(true);
    private final Servico pausado = servico(false);

    @Test
    void verificaSoOsAtivosComIntervaloVencido() {
        when(listar.executar()).thenReturn(List.of(nuncaVerificado, verificadoAgoraPouco, intervaloVencido, pausado));
        when(ultimas.executar(nuncaVerificado.id(), 1)).thenReturn(List.of());
        when(ultimas.executar(verificadoAgoraPouco.id(), 1)).thenReturn(List.of(verificacao(verificadoAgoraPouco, 10)));
        when(ultimas.executar(intervaloVencido.id(), 1)).thenReturn(List.of(verificacao(intervaloVencido, 30)));

        scheduler.verificarPendentes();

        verify(verificar).executar(nuncaVerificado.id());
        verify(verificar, never()).executar(verificadoAgoraPouco.id());
        verify(verificar).executar(intervaloVencido.id());
        verify(verificar, never()).executar(pausado.id());
    }

    @Test
    void erroEmUmServicoNaoParaOsOutros() {
        Servico outro = servico(true);
        when(listar.executar()).thenReturn(List.of(nuncaVerificado, outro));
        when(ultimas.executar(nuncaVerificado.id(), 1)).thenThrow(new RuntimeException("banco fora"));
        when(ultimas.executar(outro.id(), 1)).thenReturn(List.of());

        scheduler.verificarPendentes();

        verify(verificar).executar(outro.id());
    }

    private static Servico servico(boolean ativo) {
        return new Servico(UUID.randomUUID(), "API", "https://api.com", 30, ativo);
    }

    private static Verificacao verificacao(Servico servico, int segundosAtras) {
        return new Verificacao(UUID.randomUUID(), servico.id(), AGORA.minusSeconds(segundosAtras), true, 10);
    }
}
