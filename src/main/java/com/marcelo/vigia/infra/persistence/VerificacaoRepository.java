package com.marcelo.vigia.infra.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface VerificacaoRepository extends JpaRepository<VerificacaoEntity, UUID> {

    @Query(value = "SELECT v FROM VerificacaoEntity v WHERE v.servico.id = :servicoId ORDER BY v.momento DESC")
    List<VerificacaoEntity> ultimas(UUID servicoId, int quantidade);
}
