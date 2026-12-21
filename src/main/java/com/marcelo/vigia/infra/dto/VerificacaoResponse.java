package com.marcelo.vigia.infra.dto;


import java.time.Instant;
import java.util.UUID;

public record VerificacaoResponse(
        UUID id,
        UUID servicoId,
        Instant momento,
        boolean sucesso,
        long tempoRespostaMs
) {}

