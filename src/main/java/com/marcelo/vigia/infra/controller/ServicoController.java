package com.marcelo.vigia.infra.controller;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;
import com.marcelo.vigia.core.usecase.servico.AlterarAtivoServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.AtualizarServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.BuscarServicoPorIdUseCase;
import com.marcelo.vigia.core.usecase.servico.RemoverServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.ListarServicosUseCase;
import com.marcelo.vigia.core.usecase.servico.SalvarServicoUseCase;
import com.marcelo.vigia.infra.dto.ServicoRequest;
import com.marcelo.vigia.infra.dto.ServicoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/servicos")
public class ServicoController {

    private final ListarServicosUseCase listarServicosUseCase;
    private final BuscarServicoPorIdUseCase buscarServicoPorIdUseCase;
    private final SalvarServicoUseCase salvarServicoUseCase;
    private final AtualizarServicoUseCase atualizarServicoUseCase;
    private final AlterarAtivoServicoUseCase alterarAtivoServicoUseCase;
    private final RemoverServicoUseCase removerServicoUseCase;

    public ServicoController(ListarServicosUseCase listarServicosUseCase,
                             BuscarServicoPorIdUseCase buscarServicoPorIdUseCase,
                             SalvarServicoUseCase salvarServicoUseCase,
                             AtualizarServicoUseCase atualizarServicoUseCase,
                             AlterarAtivoServicoUseCase alterarAtivoServicoUseCase,
                             RemoverServicoUseCase removerServicoUseCase) {
        this.listarServicosUseCase = listarServicosUseCase;
        this.buscarServicoPorIdUseCase = buscarServicoPorIdUseCase;
        this.salvarServicoUseCase = salvarServicoUseCase;
        this.atualizarServicoUseCase = atualizarServicoUseCase;
        this.alterarAtivoServicoUseCase = alterarAtivoServicoUseCase;
        this.removerServicoUseCase = removerServicoUseCase;
    }

    // GET /servicos — listar serviços (ListarServicosUseCase)
    @GetMapping
    public List<ServicoResponse> listarServicos() {
        return listarServicosUseCase.executar()
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    // GET /servicos/{id} — buscar serviço (BuscarServicoPorIdUseCase)
    @GetMapping("/{id}")
    public ServicoResponse buscarServicoPorId(@PathVariable UUID id) {
        Servico servico = buscarServicoPorIdUseCase.executar(id)
                .orElseThrow(() -> new ServicoNaoEncontradoException(id));
        return paraResponse(servico);
    }

    // POST /servicos — criar serviço (SalvarServicoUseCase)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicoResponse salvarServico(@RequestBody @Valid ServicoRequest request) {
        Servico servico = new Servico(
                null,
                request.nome(),
                request.url(),
                request.intervaloSegundos()
        );
        return paraResponse(salvarServicoUseCase.executar(servico));
    }

    // PUT /servicos/{id} — atualizar nome, url e intervalo
    @PutMapping("/{id}")
    public ServicoResponse atualizarServico(@PathVariable UUID id, @RequestBody @Valid ServicoRequest request) {
        return paraResponse(atualizarServicoUseCase.executar(
                id, request.nome(), request.url(), request.intervaloSegundos()));
    }

    // PATCH /servicos/{id}/pausar — para o monitoramento automático
    @PatchMapping("/{id}/pausar")
    public ServicoResponse pausarServico(@PathVariable UUID id) {
        return paraResponse(alterarAtivoServicoUseCase.executar(id, false));
    }

    // PATCH /servicos/{id}/retomar — volta a monitorar
    @PatchMapping("/{id}/retomar")
    public ServicoResponse retomarServico(@PathVariable UUID id) {
        return paraResponse(alterarAtivoServicoUseCase.executar(id, true));
    }

    // DELETE /servicos/{id} — remove o serviço, as verificações e os incidentes dele
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerServico(@PathVariable UUID id) {
        removerServicoUseCase.executar(id);
    }

    private ServicoResponse paraResponse(Servico servico) {
        return new ServicoResponse(
                servico.id(),
                servico.nome(),
                servico.url(),
                servico.intervaloSegundos(),
                servico.ativo()
        );
    }
}
