package com.marcelo.vigia.core.usecase.incidente;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.gateway.IncidenteGateway;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class AtualizarIncidenteUseCase {

    private final IncidenteGateway incidenteGateway;
    private final Clock clock;

    public AtualizarIncidenteUseCase(IncidenteGateway incidenteGateway) {
        this(incidenteGateway, Clock.systemUTC());
    }

    public AtualizarIncidenteUseCase(IncidenteGateway incidenteGateway, Clock clock) {
        this.incidenteGateway = Objects.requireNonNull(incidenteGateway);
        this.clock = Objects.requireNonNull(clock);
    }

    public Optional<Incidente> executar(UUID incidenteId) {
        Objects.requireNonNull(incidenteId, "incidenteId é obrigatório");

        return incidenteGateway.buscarPorId(incidenteId).map(incidente -> {
            if (!incidente.ativo()) {
                return incidente;
            }
            incidente.resolver(Instant.now(clock));
            return incidenteGateway.atualizar(incidente);
        });
    }
}
