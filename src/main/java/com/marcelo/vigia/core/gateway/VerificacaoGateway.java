package com.marcelo.vigia.core.gateway;

import com.marcelo.vigia.core.entities.Verificacao;

import java.util.List;
import java.util.UUID;

public interface VerificacaoGateway {

    Verificacao salvar(Verificacao verificacao);

    List<Verificacao> buscarUltimas(UUID servicoId, int quantidade);
    Verificacao buscarPorId(UUID id);
}
