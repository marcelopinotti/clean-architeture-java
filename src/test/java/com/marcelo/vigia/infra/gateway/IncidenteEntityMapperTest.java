package com.marcelo.vigia.infra.gateway;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.enums.Status;
import com.marcelo.vigia.infra.gateway.mapper.IncidenteEntityMapper;
import com.marcelo.vigia.infra.persistence.IncidenteEntity;
import com.marcelo.vigia.infra.persistence.ServicoEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IncidenteEntityMapperTest {

    private static final UUID INCIDENTE_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID SERVICO_ID = UUID.fromString("04f7d6a5-7268-42be-a4a6-ff9474f30923");
    private static final Instant ABERTO_EM = Instant.parse("2026-01-02T03:04:05Z");

    private final EntityManager entityManager = mock(EntityManager.class);
    private final IncidenteEntityMapper mapper = new IncidenteEntityMapper(entityManager);

    @Test
    void toEntityUsaReferenciaJpaDoServico() {
        ServicoEntity servico = mock(ServicoEntity.class);
        when(entityManager.getReference(ServicoEntity.class, SERVICO_ID)).thenReturn(servico);

        IncidenteEntity entity = mapper.toEntity(
                new Incidente(INCIDENTE_ID, SERVICO_ID, ABERTO_EM, Status.ABERTO, null)
        );

        assertEquals(INCIDENTE_ID, entity.getId());
        assertSame(servico, entity.getServico());
        assertEquals(ABERTO_EM, entity.getAbertoEm());
        assertEquals(Status.ABERTO, entity.getStatus());
    }

    @Test
    void toDomainMapeiaIdDoServicoAssociado() {
        ServicoEntity servico = mock(ServicoEntity.class);
        when(servico.getId()).thenReturn(SERVICO_ID);

        IncidenteEntity entity = mock(IncidenteEntity.class);
        when(entity.getId()).thenReturn(INCIDENTE_ID);
        when(entity.getServico()).thenReturn(servico);
        when(entity.getAbertoEm()).thenReturn(ABERTO_EM);
        when(entity.getStatus()).thenReturn(Status.ABERTO);

        Incidente incidente = mapper.toDomain(entity);

        assertEquals(INCIDENTE_ID, incidente.getId());
        assertEquals(SERVICO_ID, incidente.getServicoId());
        assertEquals(ABERTO_EM, incidente.getAbertoEm());
        assertEquals(Status.ABERTO, incidente.getStatus());
    }
}
