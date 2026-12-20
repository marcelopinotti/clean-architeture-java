package com.marcelo.vigia.infra.persistence;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "verificacoes")
public class VerificacaoEntity {

    @Id
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servico_id", referencedColumnName = "id", nullable = false)
    private ServicoEntity servico;
    private Instant momento;
    private boolean sucesso;
    private long tempoRespostaMs;


    public VerificacaoEntity() {
    }

    public VerificacaoEntity(UUID id, ServicoEntity servico, Instant momento, boolean sucesso, long tempoRespostaMs) {
        this.id = id;
        this.servico = servico;
        this.momento = momento;
        this.sucesso = sucesso;
        this.tempoRespostaMs = tempoRespostaMs;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ServicoEntity getServico() {
        return servico;
    }

    public void setServico(ServicoEntity servico) {
        this.servico = servico;
    }

    public Instant getMomento() {
        return momento;
    }

    public void setMomento(Instant momento) {
        this.momento = momento;
    }

    public boolean isSucesso() {
        return sucesso;
    }

    public void setSucesso(boolean sucesso) {
        this.sucesso = sucesso;
    }

    public long getTempoRespostaMs() {
        return tempoRespostaMs;
    }

    public void setTempoRespostaMs(long tempoRespostaMs) {
        this.tempoRespostaMs = tempoRespostaMs;
    }
}