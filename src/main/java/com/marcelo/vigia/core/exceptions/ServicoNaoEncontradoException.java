package com.marcelo.vigia.core.exceptions;

import java.util.UUID;


public class ServicoNaoEncontradoException extends RuntimeException {

    public ServicoNaoEncontradoException(UUID servicoId) {
        super("Serviço não encontrado: " + servicoId);
    }
}
