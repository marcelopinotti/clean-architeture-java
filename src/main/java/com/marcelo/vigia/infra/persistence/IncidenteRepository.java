package com.marcelo.vigia.infra.persistence;

import com.marcelo.vigia.core.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IncidenteRepository extends JpaRepository<IncidenteEntity, UUID> {

    // findFirst garante 1 resultado mesmo com vários incidentes abertos
    Optional<IncidenteEntity> findFirstByServico_IdAndStatusNotOrderByAbertoEmDesc(UUID servicoId, Status status);
}
