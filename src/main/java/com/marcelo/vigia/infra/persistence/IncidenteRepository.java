package com.marcelo.vigia.infra.persistence;

import com.marcelo.vigia.core.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidenteRepository extends JpaRepository<IncidenteEntity, UUID> {

    // findFirst garante 1 resultado mesmo com vários incidentes abertos
    Optional<IncidenteEntity> findFirstByServico_IdAndStatusNotOrderByAbertoEmDesc(UUID servicoId, Status status);

    List<IncidenteEntity> findByServico_IdOrderByAbertoEmDesc(UUID servicoId);

    @Modifying
    @Query("DELETE FROM IncidenteEntity i WHERE i.servico.id = :servicoId")
    void removerPorServico(UUID servicoId);
}
