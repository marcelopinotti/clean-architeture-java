package com.marcelo.vigia.infra.controller;

import com.marcelo.vigia.core.usecase.verificacao.BuscarUltimasVerificacoesUseCase;
import com.marcelo.vigia.core.usecase.verificacao.VerificarServicoUseCase;
import com.marcelo.vigia.infra.dto.VerificacaoRequest;
import com.marcelo.vigia.infra.dto.VerificacaoResponse;
import com.marcelo.vigia.infra.gateway.mapper.VerificacaoEntityMapper;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/verificacoes")
public class VerificacaoController {

    private final VerificarServicoUseCase verificarServicoUseCase;
    private final BuscarUltimasVerificacoesUseCase buscarUltimasVerificacoesUseCase;

    private final VerificacaoEntityMapper mapper;

    public VerificacaoController(
            VerificarServicoUseCase verificarServicoUseCase,
            BuscarUltimasVerificacoesUseCase buscarUltimasVerificacoesUseCase, VerificacaoEntityMapper mapper
    ) {
        this.verificarServicoUseCase = verificarServicoUseCase;
        this.buscarUltimasVerificacoesUseCase = buscarUltimasVerificacoesUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VerificacaoResponse verificar(@RequestBody @Valid VerificacaoRequest request) {
        BeanUtils.copyProperties(request, Verificacao);
        return VerificacaoResponse.from(verificarServicoUseCase.executar(request.servicoId()));
    }

    @GetMapping
    public List<VerificacaoResponse> buscarUltimas(
            @RequestParam UUID servicoId,
            @RequestParam int quantidade
    ) {
        return buscarUltimasVerificacoesUseCase.executar(servicoId, quantidade)
                .stream()
                .map(VerificacaoResponse::from)
                .toList();
    }
}
