package com.marcelo.vigia.infra.scheduler;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.usecase.servico.ListarServicosUseCase;
import com.marcelo.vigia.core.usecase.verificacao.BuscarUltimasVerificacoesUseCase;
import com.marcelo.vigia.core.usecase.verificacao.VerificarServicoUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

// Porta de entrada igual ao controller, só que o gatilho é o relógio e não um HTTP.
// Ele também só chama use cases, sem regra de negócio.
@Component
public class VerificacaoScheduler {

    private static final Logger log = LoggerFactory.getLogger(VerificacaoScheduler.class);

    private final ListarServicosUseCase listarServicos;
    private final VerificarServicoUseCase verificarServico;
    private final BuscarUltimasVerificacoesUseCase buscarUltimas;
    private final Clock clock;

    @Autowired
    public VerificacaoScheduler(ListarServicosUseCase listarServicos, VerificarServicoUseCase verificarServico,
                                BuscarUltimasVerificacoesUseCase buscarUltimas) {
        this(listarServicos, verificarServico, buscarUltimas, Clock.systemUTC());
    }

    VerificacaoScheduler(ListarServicosUseCase listarServicos, VerificarServicoUseCase verificarServico,
                         BuscarUltimasVerificacoesUseCase buscarUltimas, Clock clock) {
        this.listarServicos = listarServicos;
        this.verificarServico = verificarServico;
        this.buscarUltimas = buscarUltimas;
        this.clock = clock;
    }

    // Roda a cada 10s (o intervalo mínimo do domínio) e respeita o intervaloSegundos de cada serviço.
    // A última verificação vem do banco, então reiniciar o app não faz verificar tudo de novo.
    // ponytail: 1 consulta por serviço a cada ciclo; com milhares de serviços, buscar as últimas numa query só
    @Scheduled(fixedDelay = 10_000)
    public void verificarPendentes() {
        Instant agora = Instant.now(clock);
        for (Servico servico : listarServicos.executar()) {
            if (!servico.ativo()) continue;
            try {
                List<Verificacao> ultima = buscarUltimas.executar(servico.id(), 1);
                boolean cedoDemais = !ultima.isEmpty()
                        && agora.isBefore(ultima.getFirst().momento().plusSeconds(servico.intervaloSegundos()));
                if (cedoDemais) continue;
                verificarServico.executar(servico.id());
            } catch (Exception e) { // um serviço com erro não pode parar a verificação dos outros
                log.error("Falha ao verificar serviço {}", servico.id(), e);
            }
        }
    }
}
