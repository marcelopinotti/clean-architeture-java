package com.marcelo.vigia.infra.dto;

import com.marcelo.vigia.core.entities.Servico;

import java.util.UUID;

// O que sai pela API.
public record ServicoResponse(UUID id, String nome, String url, int intervaloSegundos) {


}
