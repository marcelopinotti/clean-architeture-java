package com.marcelo.vigia.core.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicoTest {

    @Test
    void intervaloMinimo() {
        var e = assertThrows(IllegalArgumentException.class,
                () -> new Servico(null, "Teste", "https://teste.com", 5));
        assertEquals("Intervalo mínimo é de 10 segundos", e.getMessage());
    }
}
