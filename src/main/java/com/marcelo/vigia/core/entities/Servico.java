package com.marcelo.vigia.core.entities;

import java.util.UUID;

public record Servico(UUID id, String nome, String url, int intervaloSegundos) {

    public Servico {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome é obrigatório");
        if (intervaloSegundos < 10)
            throw new IllegalArgumentException("Intervalo mínimo é de 10 segundos");
    }
}