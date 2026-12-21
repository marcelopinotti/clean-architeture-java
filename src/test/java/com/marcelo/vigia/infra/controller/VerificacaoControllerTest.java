package com.marcelo.vigia.infra.controller;

import com.marcelo.vigia.core.entities.Verificacao;
import com.marcelo.vigia.core.exceptions.QuantidadeInvalidaException;
import com.marcelo.vigia.core.usecase.verificacao.BuscarUltimasVerificacoesUseCase;
import com.marcelo.vigia.core.usecase.verificacao.BuscarVerificacaoPorIdUseCase;
import com.marcelo.vigia.core.usecase.verificacao.VerificarServicoUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VerificacaoController.class)
class VerificacaoControllerTest {

    private static final UUID SERVICO_ID = UUID.fromString("04f7d6a5-7268-42be-a4a6-ff9474f30923");
    private static final UUID VERIFICACAO_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final Verificacao VERIFICACAO = new Verificacao(
            VERIFICACAO_ID,
            SERVICO_ID,
            Instant.parse("2026-01-02T03:04:05Z"),
            true,
            42
    );

    @Autowired
    MockMvc mvc;

    @MockitoBean
    VerificarServicoUseCase verificarServico;

    @MockitoBean
    BuscarUltimasVerificacoesUseCase buscarUltimas;

    @MockitoBean
    BuscarVerificacaoPorIdUseCase buscarVerificacaoPorId;

    @Test
    void postDisparaVerificacaoERetornaResposta() throws Exception {
        when(verificarServico.executar(SERVICO_ID)).thenReturn(VERIFICACAO);

        mvc.perform(post("/verificacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"servicoId":"04f7d6a5-7268-42be-a4a6-ff9474f30923"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(VERIFICACAO_ID.toString()))
                .andExpect(jsonPath("$.servicoId").value(SERVICO_ID.toString()))
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.tempoRespostaMs").value(42));
    }

    @Test
    void postRejeitaRequestSemServicoId() throws Exception {
        mvc.perform(post("/verificacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getRetornaUltimasVerificacoesDoServico() throws Exception {
        when(buscarUltimas.executar(SERVICO_ID, 2)).thenReturn(List.of(VERIFICACAO));

        mvc.perform(get("/verificacoes")
                        .param("servicoId", SERVICO_ID.toString())
                        .param("quantidade", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(VERIFICACAO_ID.toString()));

        verify(buscarUltimas).executar(SERVICO_ID, 2);
    }

    @Test
    void getComQuantidadeInvalidaRetorna400() throws Exception {
        when(buscarUltimas.executar(SERVICO_ID, 0)).thenThrow(new QuantidadeInvalidaException(0));

        mvc.perform(get("/verificacoes")
                        .param("servicoId", SERVICO_ID.toString())
                        .param("quantidade", "0"))
                .andExpect(status().isBadRequest());
    }
}
