package com.marcelo.vigia.infra.gateway.mapper;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.infra.persistence.IncidenteEntity;
import com.marcelo.vigia.infra.persistence.ServicoEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class IncidenteEntityMapper {

    private final EntityManager entityManager;

    public IncidenteEntityMapper(EntityManager entityManager) {
        this.entityManager = Objects.requireNonNull(entityManager, "entityManager is required");
    }

    public IncidenteEntity toEntity(Incidente incidente) {
        Objects.requireNonNull(incidente, "incidente is required");
        return new IncidenteEntity(
                incidente.getId(),
                entityManager.getReference(ServicoEntity.class, incidente.getServicoId()),
                incidente.getAbertoEm(),
                incidente.getStatus(),
                incidente.getResolvidoEm()
        );
    }

    public Incidente toDomain(IncidenteEntity entity) {
        Objects.requireNonNull(entity, "entity is required");
        return new Incidente(
                entity.getId(),
                entity.getServico().getId(),
                entity.getAbertoEm(),
                entity.getStatus(),
                entity.getResolvidoEm()
        );
    }
}
