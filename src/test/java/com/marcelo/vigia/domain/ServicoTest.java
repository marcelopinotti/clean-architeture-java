package com.marcelo.vigia.domain;

import com.marcelo.vigia.core.entities.Servico;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ServicoTest {

    @Test
    void intervaloMinimo() {
        try {
            new Servico(null, "Teste", "https://teste.com", 5);
        } catch (IllegalArgumentException e) {
            assertEquals("Intervalo mínimo é de 10 segundos", e.getMessage());
        }

    }
}