package com.marcelo.vigia.core.usecase.incidente;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.gateway.IncidenteGateway;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class ReconhecerIncidenteUseCase {

    private final IncidenteGateway incidenteGateway;

    public ReconhecerIncidenteUseCase(IncidenteGateway incidenteGateway) {
        this.incidenteGateway = Objects.requireNonNull(incidenteGateway);
    }

    public Optional<Incidente> executar(UUID incidenteId) {
        Objects.requireNonNull(incidenteId, "incidenteId é obrigatório");
        return incidenteGateway.buscarPorId(incidenteId).map(incidente -> {
            incidente.reconhecer();
            return incidenteGateway.atualizar(incidente);
        });
    }
}
