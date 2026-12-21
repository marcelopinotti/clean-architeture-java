package com.marcelo.vigia.core.entities;

import com.marcelo.vigia.core.enums.Status;

import java.time.Instant;
import java.util.UUID;

public class Incidente {

    private UUID id;
    private  UUID servicoId;
    private  Instant abertoEm;
    private Status status;
    private Instant resolvidoEm;


    public Incidente(UUID id, UUID servicoId, Instant abertoEm, Status status, Instant resolvidoEm) {
        this.id = id;
        this.servicoId = servicoId;
        this.abertoEm = abertoEm;
        this.status = status;
        this.resolvidoEm = resolvidoEm;
    }


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getServicoId() {
        return servicoId;
    }

    public void setServicoId(UUID servicoId) {
        this.servicoId = servicoId;
    }

    public Instant getAbertoEm() {
        return abertoEm;
    }

    public void setAbertoEm(Instant abertoEm) {
        this.abertoEm = abertoEm;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Instant getResolvidoEm() {
        return resolvidoEm;
    }

    public void setResolvidoEm(Instant resolvidoEm) {
        this.resolvidoEm = resolvidoEm;
    }

    public boolean ativo() {
        return status != Status.RESOLVIDO;
    }

    // Falhou de novo enquanto ainda estava ABERTO
    public void escalar() {
        if (status == Status.ABERTO) status = Status.ESCALADO;
    }

    public void reconhecer() {
        if (status == Status.RESOLVIDO)
            throw new IllegalStateException("Incidente já resolvido não pode ser reconhecido");
        status = Status.RECONHECIDO;
    }

    // Resolver de novo não muda o horário original
    public void resolver(Instant agora) {
        if (status == Status.RESOLVIDO) return;
        status = Status.RESOLVIDO;
        resolvidoEm = agora;
    }
}
