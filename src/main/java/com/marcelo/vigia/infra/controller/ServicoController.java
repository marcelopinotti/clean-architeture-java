package com.marcelo.vigia.infra.controller;

import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;
import com.marcelo.vigia.core.usecase.servico.BuscarServicoPorIdUseCase;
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

    private final SalvarServicoUseCase salvarServico;
    private final BuscarServicoPorIdUseCase buscarServicoPorId;
    private final ListarServicosUseCase listarServicos;
    

    public ServicoController(SalvarServicoUseCase salvarServico,
                             BuscarServicoPorIdUseCase buscarServicoPorId,
                             ListarServicosUseCase listarServicos) {
        this.salvarServico = salvarServico;
        this.buscarServicoPorId = buscarServicoPorId;
        this.listarServicos = listarServicos;
    }


}
