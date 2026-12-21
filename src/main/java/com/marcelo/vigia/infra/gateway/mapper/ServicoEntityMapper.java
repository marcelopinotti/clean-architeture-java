package com.marcelo.vigia.infra.gateway.mapper;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.infra.persistence.ServicoEntity;
import org.springframework.stereotype.Component;

@Component
public class ServicoEntityMapper {

    public ServicoEntity toEntity(Servico servico) {
        return new ServicoEntity(
                servico.id(),
                servico.nome(),
                servico.url(),
                servico.intervaloSegundos(),
                servico.ativo()
        );
    }

    public Servico toDomain(ServicoEntity entity) {
        return new Servico(
                entity.getId(),
                entity.getNome(),
                entity.getUrl(),
                entity.getIntervaloSegundos(),
                entity.isAtivo()
        );
    }
}
