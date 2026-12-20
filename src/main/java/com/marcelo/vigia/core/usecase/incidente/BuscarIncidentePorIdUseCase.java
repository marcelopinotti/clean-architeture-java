package com.marcelo.vigia.core.usecase.incidente;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.gateway.IncidenteGateway;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class BuscarIncidentePorIdUseCase {

    private final IncidenteGateway incidenteGateway;

    public BuscarIncidentePorIdUseCase(IncidenteGateway incidenteGateway) {
        this.incidenteGateway = Objects.requireNonNull(incidenteGateway);
    }

    public Optional<Incidente> executar(UUID incidenteId) {
        Objects.requireNonNull(incidenteId, "incidenteId é obrigatório");
        return incidenteGateway.buscarPorId(incidenteId);
    }
}
