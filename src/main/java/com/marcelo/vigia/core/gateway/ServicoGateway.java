package com.marcelo.vigia.core.gateway;

import com.marcelo.vigia.core.entities.Servico;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServicoGateway {

    Servico salvar(Servico servico);

    Optional<Servico> buscarPorId(UUID id);

    List<Servico> listarTodos();

    // Remove o serviço junto com as verificações e incidentes dele
    void remover(UUID id);
}
