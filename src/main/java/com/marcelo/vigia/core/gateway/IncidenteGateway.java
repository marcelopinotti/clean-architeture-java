package com.marcelo.vigia.core.gateway;

import com.marcelo.vigia.core.entities.Incidente;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncidenteGateway {

    Incidente salvar(Incidente incidente);

    Optional<Incidente> buscarPorId(UUID id);

    Optional<Incidente> buscarAtivoPorServico(UUID servicoId);

    List<Incidente> buscarPorServico(UUID servicoId);


    Incidente atualizar(Incidente incidente);
}
