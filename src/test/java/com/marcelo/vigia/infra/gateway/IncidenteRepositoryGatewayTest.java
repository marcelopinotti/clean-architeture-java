package com.marcelo.vigia.infra.gateway;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.enums.Status;
import com.marcelo.vigia.infra.gateway.mapper.IncidenteEntityMapper;
import com.marcelo.vigia.infra.persistence.IncidenteEntity;
import com.marcelo.vigia.infra.persistence.IncidenteRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IncidenteRepositoryGatewayTest {

    private static final UUID INCIDENTE_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID SERVICO_ID = UUID.fromString("04f7d6a5-7268-42be-a4a6-ff9474f30923");
    private static final Incidente INCIDENTE = new Incidente(
            INCIDENTE_ID,
            SERVICO_ID,
            Instant.parse("2026-01-02T03:04:05Z"),
            Status.ABERTO,
            null
    );

    private final IncidenteRepository repository = mock(IncidenteRepository.class);
    private final IncidenteEntityMapper mapper = mock(IncidenteEntityMapper.class);
    private final IncidenteRepositoryGateway gateway = new IncidenteRepositoryGateway(repository, mapper);

    @Test
    void salvarConverteDominioParaEntidadeEConverteRespostaParaDominio() {
        IncidenteEntity entity = mock(IncidenteEntity.class);
        when(mapper.toEntity(INCIDENTE)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDomain(entity)).thenReturn(INCIDENTE);

        Incidente salvo = gateway.salvar(INCIDENTE);

        assertEquals(INCIDENTE.getId(), salvo.getId());
        assertEquals(INCIDENTE.getServicoId(), salvo.getServicoId());
        assertEquals(INCIDENTE.getAbertoEm(), salvo.getAbertoEm());
        assertEquals(INCIDENTE.getStatus(), salvo.getStatus());
        verify(mapper).toEntity(INCIDENTE);
        verify(repository).save(entity);
        verify(mapper).toDomain(entity);
    }

    @Test
    void buscarAtivoPorServicoIgnoraIncidentesResolvidos() {
        IncidenteEntity entity = mock(IncidenteEntity.class);
        when(repository.findFirstByServico_IdAndStatusNotOrderByAbertoEmDesc(SERVICO_ID, Status.RESOLVIDO))
                .thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(INCIDENTE);

        Optional<Incidente> encontrado = gateway.buscarAtivoPorServico(SERVICO_ID);

        assertEquals(Optional.of(INCIDENTE.getId()), encontrado.map(Incidente::getId));
        verify(repository).findFirstByServico_IdAndStatusNotOrderByAbertoEmDesc(SERVICO_ID, Status.RESOLVIDO);
        verify(mapper).toDomain(entity);
    }
}
