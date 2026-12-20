package com.marcelo.vigia.infra.dto;


import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record VerificacaoRequest(@NotNull UUID servicoId) {
}
