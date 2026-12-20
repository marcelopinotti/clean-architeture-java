package com.marcelo.vigia.infra.scheduler;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.usecase.servico.ListarServicosUseCase;
import com.marcelo.vigia.core.usecase.verificacao.VerificarServicoUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Porta de entrada igual ao controller, só que o gatilho é o relógio e não um HTTP.
// Ele também só chama use cases, sem regra de negócio.
//
// TODO: descomente o @Component depois de implementar o VerificacaoGateway
// e registrar o VerificarServicoUseCase em config/. Antes disso, o app não sobe por falta de bean.
// @Component
public class VerificacaoScheduler {

    private static final Logger log = LoggerFactory.getLogger(VerificacaoScheduler.class);

    private final ListarServicosUseCase listarServicos;
    private final VerificarServicoUseCase verificarServico;
    // ponytail: guardado em memória, então zera quando o app reinicia; para persistir, use a última verificação do banco
    private final Map<UUID, Instant> proximaVerificacao = new ConcurrentHashMap<>();

    public VerificacaoScheduler(ListarServicosUseCase listarServicos, VerificarServicoUseCase verificarServico) {
        this.listarServicos = listarServicos;
        this.verificarServico = verificarServico;
    }

    // Roda a cada 10s (o intervalo mínimo do domínio) e respeita o intervaloSegundos de cada serviço
    @Scheduled(fixedDelay = 10_000)
    public void verificarPendentes() {
        Instant agora = Instant.now();
        for (Servico servico : listarServicos.executar()) {
            if (agora.isBefore(proximaVerificacao.getOrDefault(servico.id(), Instant.MIN))) continue;
            try {
                verificarServico.executar(servico.id());
            } catch (Exception e) { // um serviço com erro não pode parar a verificação dos outros
                log.error("Falha ao verificar serviço {}", servico.id(), e);
            }
            proximaVerificacao.put(servico.id(), agora.plusSeconds(servico.intervaloSegundos()));
        }
    }
}
