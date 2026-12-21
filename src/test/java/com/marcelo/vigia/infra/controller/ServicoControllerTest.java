package com.marcelo.vigia.infra.controller;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.exceptions.ServicoNaoEncontradoException;
import com.marcelo.vigia.core.usecase.servico.AlterarAtivoServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.AtualizarServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.BuscarServicoPorIdUseCase;
import com.marcelo.vigia.core.usecase.servico.RemoverServicoUseCase;
import com.marcelo.vigia.core.usecase.servico.ListarServicosUseCase;
import com.marcelo.vigia.core.usecase.servico.SalvarServicoUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Exemplo de teste da camada web: sobe só o MVC (sem banco) e mocka os use cases.
@WebMvcTest(ServicoController.class)
class ServicoControllerTest {

    private static final UUID ID = UUID.fromString("04f7d6a5-7268-42be-a4a6-ff9474f30923");

    @Autowired MockMvc mvc;
    @MockitoBean SalvarServicoUseCase salvarServico;
    @MockitoBean BuscarServicoPorIdUseCase buscarServicoPorId;
    @MockitoBean ListarServicosUseCase listarServicos;
    @MockitoBean AtualizarServicoUseCase atualizarServico;
    @MockitoBean AlterarAtivoServicoUseCase alterarAtivo;
    @MockitoBean RemoverServicoUseCase removerServico;

    @Test
    void atualizarRetorna200() throws Exception {
        when(atualizarServico.executar(ID, "Nova", "https://nova.com", 60))
                .thenReturn(new Servico(ID, "Nova", "https://nova.com", 60));

        mvc.perform(put("/servicos/{id}", ID).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Nova","url":"https://nova.com","intervaloSegundos":60}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Nova"));
    }

    @Test
    void pausarRetornaServicoInativo() throws Exception {
        when(alterarAtivo.executar(ID, false)).thenReturn(new Servico(ID, "API", "https://api.com", 30, false));

        mvc.perform(patch("/servicos/{id}/pausar", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void removerRetorna204() throws Exception {
        mvc.perform(delete("/servicos/{id}", ID)).andExpect(status().isNoContent());
    }

    @Test
    void removerInexistenteRetorna404() throws Exception {
        doThrow(new ServicoNaoEncontradoException(ID)).when(removerServico).executar(ID);

        mvc.perform(delete("/servicos/{id}", ID)).andExpect(status().isNotFound());
    }

    @Test
    void criarRetorna201ComOServicoSalvo() throws Exception {
        when(salvarServico.executar(any())).thenReturn(new Servico(ID, "API", "https://api.com", 30));

        mvc.perform(post("/servicos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"API","url":"https://api.com","intervaloSegundos":30}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID.toString()));
    }

    @Test
    void criarComIntervaloInvalidoRetorna400() throws Exception {
        mvc.perform(post("/servicos").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"API","url":"https://api.com","intervaloSegundos":5}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarInexistenteRetorna404() throws Exception {
        when(buscarServicoPorId.executar(ID)).thenReturn(Optional.empty());

        mvc.perform(get("/servicos/{id}", ID)).andExpect(status().isNotFound());
    }
}
