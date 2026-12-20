package com.marcelo.vigia.infra.config;

import com.marcelo.vigia.core.gateway.IncidenteGateway;
import com.marcelo.vigia.core.gateway.ServicoGateway;
import com.marcelo.vigia.core.gateway.VerificacaoGateway;
import com.marcelo.vigia.core.gateway.VerificadorHttp;
import com.marcelo.vigia.core.usecase.incidente.BuscarIncidenteAtivoPorServicoUseCase;
import com.marcelo.vigia.core.usecase.incidente.BuscarIncidentePorIdUseCase;
import com.marcelo.vigia.core.usecase.servico.BuscarServicoPorIdUseCase;
import com.marcelo.vigia.core.usecase.servico.ListarServicosUseCase;
import com.marcelo.vigia.core.usecase.servico.SalvarServicoUseCase;
import com.marcelo.vigia.core.usecase.verificacao.BuscarUltimasVerificacoesUseCase;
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
            VerificadorHttp verificadorHttp
    ) {
        return new VerificarServicoUseCase(servicoGateway, verificacaoGateway, verificadorHttp);
    }
}
