package com.marcelo.vigia.infra.dto;

import com.marcelo.vigia.core.entities.Servico;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ServicoRequest(
        @NotBlank String nome,
        @NotBlank String url,
        @Min(10) int intervaloSegundos
) {


}
