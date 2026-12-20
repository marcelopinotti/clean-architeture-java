package com.marcelo.vigia.core.entities;


import java.time.Instant;
import java.util.UUID;

public record Verificacao(UUID id, UUID servicoId, Instant momento, boolean sucesso, long tempoRespostaMs) {
}
