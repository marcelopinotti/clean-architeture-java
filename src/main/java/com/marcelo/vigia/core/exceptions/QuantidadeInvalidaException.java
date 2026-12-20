package com.marcelo.vigia.core.exceptions;

public class QuantidadeInvalidaException extends RuntimeException {
    public QuantidadeInvalidaException( int quantidade) {
        super("Quantidade inválida: " + quantidade);
    }
}
