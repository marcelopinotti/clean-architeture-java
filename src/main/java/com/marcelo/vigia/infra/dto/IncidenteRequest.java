package com.marcelo.vigia.infra.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record IncidenteRequest(
        @NotNull UUID servicoId
) {
}
