package com.marcelo.vigia.infra.dto;

import java.util.UUID;

public record ServicoResponse(UUID id, String nome, String url, int intervaloSegundos, boolean ativo) {
}
