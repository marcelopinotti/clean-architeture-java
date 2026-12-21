package com.marcelo.vigia.core.usecase.incidente;

import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.gateway.IncidenteGateway;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class BuscarIncidentesPorServicoUseCase {

    private final IncidenteGateway incidenteGateway;

    public BuscarIncidentesPorServicoUseCase(IncidenteGateway incidenteGateway) {
        this.incidenteGateway = incidenteGateway;
    }

    public List<Incidente> executar(UUID servicoId) {
        Objects.requireNonNull(incidenteGateway);
        Objects.requireNonNull(servicoId);
        return incidenteGateway.buscarPorServico(servicoId);
    }
}
