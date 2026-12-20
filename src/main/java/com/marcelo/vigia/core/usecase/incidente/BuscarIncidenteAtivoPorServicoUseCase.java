package com.marcelo.vigia.core.usecase.incidente;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.gateway.IncidenteGateway;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class BuscarIncidenteAtivoPorServicoUseCase {

    private final IncidenteGateway incidenteGateway;

    public BuscarIncidenteAtivoPorServicoUseCase(IncidenteGateway incidenteGateway) {
        this.incidenteGateway = Objects.requireNonNull(incidenteGateway);
    }

    public Optional<Incidente> executar(UUID servicoId) {
        Objects.requireNonNull(servicoId, "servicoId é obrigatório");
        return incidenteGateway.buscarAtivoPorServico(servicoId);
    }
}
