package com.marcelo.vigia.infra.config;

import com.marcelo.vigia.core.gateway.IncidenteGateway;
import com.marcelo.vigia.core.gateway.ServicoGateway;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import com.marcelo.vigia.core.gateway.VerificadorHttp;
import com.marcelo.vigia.core.usecase.incidente.AtualizarIncidenteUseCase;
import com.marcelo.vigia.core.usecase.incidente.BuscarIncidenteAtivoPorServicoUseCase;
import com.marcelo.vigia.core.usecase.incidente.BuscarIncidentePorIdUseCase;
import com.marcelo.vigia.core.usecase.incidente.BuscarIncidentesPorServicoUseCase;
import com.marcelo.vigia.core.usecase.incidente.ReconhecerIncidenteUseCase;
import com.marcelo.vigia.core.usecase.servico.AlterarAtivoServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.AtualizarServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.BuscarServicoPorIdUseCase;
import com.marcelo.vigia.core.usecase.servico.RemoverServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.ListarServicosUseCase;
import com.marcelo.vigia.core.usecase.servico.SalvarServicoUseCase;
import com.marcelo.vigia.core.usecase.verificacao.BuscarUltimasVerificacoesUseCase;
import com.marcelo.vigia.core.usecase.verificacao.BuscarVerificacaoPorIdUseCase;
import com.marcelo.vigia.core.usecase.verificacao.VerificarServicoUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class BeanConfig {

    @Bean
    public SalvarServicoUseCase salvarServicoUseCase(ServicoGateway gateway) {
        return new SalvarServicoUseCase(gateway);
    }

    @Bean
    public BuscarServicoPorIdUseCase buscarServicoPorIdUseCase(ServicoGateway gateway) {
        return new BuscarServicoPorIdUseCase(gateway);
    }

    @Bean
    public ListarServicosUseCase listarServicosUseCase(ServicoGateway gateway) {
        return new ListarServicosUseCase(gateway);
    }

    @Bean
    public BuscarIncidentePorIdUseCase buscarIncidentePorIdUseCase(IncidenteGateway gateway) {
        return new BuscarIncidentePorIdUseCase(gateway);
    }

    @Bean
    public BuscarIncidenteAtivoPorServicoUseCase buscarIncidenteAtivoPorServicoUseCase(IncidenteGateway gateway) {
        return new BuscarIncidenteAtivoPorServicoUseCase(gateway);
    }

    @Bean
    public BuscarUltimasVerificacoesUseCase buscarUltimasVerificacoesUseCase(VerificacaoGateway gateway) {
        return new BuscarUltimasVerificacoesUseCase(gateway);
    }

    @Bean
    public VerificarServicoUseCase verificarServicoUseCase(
            ServicoGateway servicoGateway,
            VerificacaoGateway verificacaoGateway,
            IncidenteGateway incidenteGateway,
            VerificadorHttp verificadorHttp
    ) {
        return new VerificarServicoUseCase(servicoGateway, verificacaoGateway, incidenteGateway, verificadorHttp);
    }

    @Bean
    public BuscarVerificacaoPorIdUseCase buscarVerificacaoPorIdUseCase(VerificacaoGateway gateway) {
        return new BuscarVerificacaoPorIdUseCase(gateway);
    }

    @Bean
    public BuscarIncidentesPorServicoUseCase buscarIncidentesPorServicoUseCase(IncidenteGateway gateway) {
        return new BuscarIncidentesPorServicoUseCase(gateway);
    }

    @Bean
    public AtualizarIncidenteUseCase atualizarIncidenteUseCase(IncidenteGateway gateway) {
        return new AtualizarIncidenteUseCase(gateway);
    }

    @Bean
    public ReconhecerIncidenteUseCase reconhecerIncidenteUseCase(IncidenteGateway gateway) {
        return new ReconhecerIncidenteUseCase(gateway);
    }

    @Bean
    public AtualizarServicoUseCase atualizarServicoUseCase(ServicoGateway gateway) {
        return new AtualizarServicoUseCase(gateway);
    }

    @Bean
    public AlterarAtivoServicoUseCase alterarAtivoServicoUseCase(ServicoGateway gateway) {
        return new AlterarAtivoServicoUseCase(gateway);
    }

    @Bean
    public RemoverServicoUseCase removerServicoUseCase(ServicoGateway gateway) {
        return new RemoverServicoUseCase(gateway);
    }
}
