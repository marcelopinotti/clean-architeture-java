package com.marcelo.vigia.infra.controller;


import com.marcelo.vigia.core.entities.Incidente;
import com.marcelo.vigia.core.usecase.incidente.AtualizarIncidenteUseCase;
import com.marcelo.vigia.core.usecase.incidente.BuscarIncidenteAtivoPorServicoUseCase;
import com.marcelo.vigia.core.usecase.incidente.BuscarIncidentePorIdUseCase;
import com.marcelo.vigia.core.usecase.incidente.BuscarIncidentesPorServicoUseCase;
import com.marcelo.vigia.core.usecase.incidente.ReconhecerIncidenteUseCase;
import com.marcelo.vigia.infra.dto.IncidenteResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/incidentes")
public class IncidenteController {

    private final BuscarIncidentePorIdUseCase buscarIncidentePorId;

    private final BuscarIncidenteAtivoPorServicoUseCase buscarIncidenteAtivoPorServico;

    private final BuscarIncidentesPorServicoUseCase buscarIncidentesPorServico;
    
    private final AtualizarIncidenteUseCase atualizarIncidenteUseCase;

    private final ReconhecerIncidenteUseCase reconhecerIncidenteUseCase;

    public IncidenteController(BuscarIncidentePorIdUseCase buscarIncidentePorId,
                               BuscarIncidenteAtivoPorServicoUseCase buscarIncidenteAtivoPorServico,
                               BuscarIncidentesPorServicoUseCase buscarIncidentesPorServico,
                               AtualizarIncidenteUseCase atualizarIncidenteUseCase,
                               ReconhecerIncidenteUseCase reconhecerIncidenteUseCase) {
        this.buscarIncidentePorId = buscarIncidentePorId;
        this.buscarIncidenteAtivoPorServico = buscarIncidenteAtivoPorServico;
        this.buscarIncidentesPorServico = buscarIncidentesPorServico;
        this.atualizarIncidenteUseCase = atualizarIncidenteUseCase;
        this.reconhecerIncidenteUseCase = reconhecerIncidenteUseCase;
    }

    @GetMapping("/{incidenteId}")
    public IncidenteResponse buscarIncidentePorId(@PathVariable UUID incidenteId) {
        return buscarIncidentePorId.executar(incidenteId)
                .map(this::paraResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidente não encontrado"));
    }

    // GET /incidentes/ativo?servicoId={id} — buscar incidente ativo do serviço
    // (BuscarIncidenteAtivoPorServicoUseCase)
    @GetMapping("/ativo/{servicoId}")
    public IncidenteResponse buscarIncidenteAtivoPorServico(@PathVariable UUID servicoId){
        return buscarIncidenteAtivoPorServico.executar(servicoId)
                .map(this::paraResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nenhum incidente ativo encontrado para o serviço"));
    }

    // GET /incidentes?servicoId={id} — listar histórico de incidentes
    // (precisa de um novo use case)
    @GetMapping(params = "servicoId")
    public List<IncidenteResponse> listarIncidentes(@RequestParam UUID servicoId){
        return buscarIncidentesPorServico.executar(servicoId)
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    // PATCH /incidentes/{incidenteId} — resolver incidente (AtualizarIncidenteUseCase)
    @PatchMapping("/{incidenteId}")
    public IncidenteResponse resolverIncidente(@PathVariable UUID incidenteId) {
        return atualizarIncidenteUseCase.executar(incidenteId)
                .map(this::paraResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidente não encontrado"));
    }

    // PATCH /incidentes/{incidenteId}/reconhecer — alguém assumiu o incidente
    @PatchMapping("/{incidenteId}/reconhecer")
    public IncidenteResponse reconhecerIncidente(@PathVariable UUID incidenteId) {
        return reconhecerIncidenteUseCase.executar(incidenteId)
                .map(this::paraResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidente não encontrado"));
    }

    private IncidenteResponse paraResponse(Incidente incidente) {
        return new IncidenteResponse(
                incidente.getId(),
                incidente.getServicoId(),
                incidente.getAbertoEm(),
                incidente.getStatus(),
                incidente.getResolvidoEm()
        );
    }
}
