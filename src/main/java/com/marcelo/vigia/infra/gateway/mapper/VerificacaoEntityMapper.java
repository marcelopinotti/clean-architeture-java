package com.marcelo.vigia.infra.gateway.mapper;


import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.infra.persistence.ServicoEntity;
import com.marcelo.vigia.infra.persistence.VerificacaoEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class VerificacaoEntityMapper {

    private final EntityManager entityManager;

    public VerificacaoEntityMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public VerificacaoEntity toEntity(Verificacao verificacao) {
        return new VerificacaoEntity(
                verificacao.id(),
                entityManager.getReference(ServicoEntity.class, verificacao.servicoId()),
                verificacao.momento(),
                verificacao.sucesso(),
                verificacao.tempoRespostaMs()
        );
    }

    public Verificacao toDomain(VerificacaoEntity entity) {
        return new Verificacao(
                entity.getId(),
                entity.getServico().getId(),
                entity.getMomento(),
                entity.isSucesso(),
                entity.getTempoRespostaMs()
        );
    }
}
