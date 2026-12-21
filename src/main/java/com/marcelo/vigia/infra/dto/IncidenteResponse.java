package com.marcelo.vigia.infra.dto;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.enums.Status;

import java.time.Instant;
import java.util.UUID;

public record IncidenteResponse(
        UUID id,
        UUID servicoId,
        Instant abertoEm,
        Status status,
        Instant resolvidoEm
) {
}
