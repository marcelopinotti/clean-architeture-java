package com.marcelo.vigia.infra.controller;


import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.usecase.verificacao.BuscarUltimasVerificacoesUseCase;
import com.marcelo.vigia.core.usecase.verificacao.BuscarVerificacaoPorIdUseCase;
import com.marcelo.vigia.core.usecase.verificacao.VerificarServicoUseCase;
import com.marcelo.vigia.infra.dto.VerificacaoRequest;
import com.marcelo.vigia.infra.dto.VerificacaoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/verificacoes")
public class VerificacaoController {

    private final VerificarServicoUseCase verificarServicoUseCase;
    private final BuscarUltimasVerificacoesUseCase buscarUltimasVerificacoesUseCase;

    private final BuscarVerificacaoPorIdUseCase buscarVerificacaoPorIdUseCase;

    public VerificacaoController(VerificarServicoUseCase verificarServicoUseCase, BuscarUltimasVerificacoesUseCase buscarUltimasVerificacoesUseCase,
                                 BuscarVerificacaoPorIdUseCase buscarVerificacaoPorIdUseCase) {
        this.verificarServicoUseCase = verificarServicoUseCase;
        this.buscarUltimasVerificacoesUseCase = buscarUltimasVerificacoesUseCase;
        this.buscarVerificacaoPorIdUseCase = buscarVerificacaoPorIdUseCase;
    }

    // POST /verificacoes — executar verificação; recebe servicoId no VerificacaoRequest
    // (VerificarServicoUseCase)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VerificacaoResponse executarVerificacao(@RequestBody @Valid VerificacaoRequest verificacaoRequest) {
        Verificacao verificacao = verificarServicoUseCase.executar(verificacaoRequest.servicoId());
        return paraResponse(verificacao);
    }

    // GET /verificacoes?servicoId={id}&quantidade=10 — consultar verificações recentes
    // (BuscarUltimasVerificacoesUseCase)
    @GetMapping
    public List<VerificacaoResponse> consultarVerificacoesRecentes(@RequestParam UUID servicoId, @RequestParam int quantidade) {
        return buscarUltimasVerificacoesUseCase.executar(servicoId, quantidade).stream()
                .map(this::paraResponse)
                .toList();
    }

    // GET /verificacoes/{verificacaoId} — buscar uma verificação específica
    // (BuscarVerificacaoPorIdUseCase)
    @GetMapping("/{verificacaoId}")
    public VerificacaoResponse buscarVerificacaoPorId(@PathVariable UUID verificacaoId) {
        Verificacao verificacao = buscarVerificacaoPorIdUseCase.executar(verificacaoId);
        if (verificacao == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Verificação não encontrada");
        }
        return paraResponse(verificacao);
    }


    private VerificacaoResponse paraResponse(Verificacao verificacao) {
        return new VerificacaoResponse(
                verificacao.id(),
                verificacao.servicoId(),
                verificacao.momento(),
                verificacao.sucesso(),
                verificacao.tempoRespostaMs()
        );
    }
}
