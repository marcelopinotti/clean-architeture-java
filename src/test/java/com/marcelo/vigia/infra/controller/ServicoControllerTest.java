package com.marcelo.vigia.infra.controller;

import com.marcelo.vigia.core.entities.Servico;
import com.marcelo.vigia.core.usecase.servico.BuscarServicoPorIdUseCase;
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
import static org.mockito.Mockito.when;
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
