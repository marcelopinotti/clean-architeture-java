package com.marcelo.vigia.infra.persistence;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface VerificacaoRepository extends JpaRepository<VerificacaoEntity, UUID> {

    List<VerificacaoEntity> findByServico_IdOrderByMomentoDesc(UUID servicoId, Limit limit);

    @Modifying
    @Query("DELETE FROM VerificacaoEntity v WHERE v.servico.id = :servicoId")
    void removerPorServico(UUID servicoId);
}
