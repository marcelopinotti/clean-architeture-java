package com.marcelo.vigia.infra.persistence;

import com.marcelo.vigia.core.enums.Status;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "incidentes",
        indexes = @Index(name = "idx_incidentes_servico_status_aberto", columnList = "servico_id, status, aberto_em")
)
public class IncidenteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servico_id", nullable = false)
    private ServicoEntity servico;

    @Column(name = "aberto_em", nullable = false)
    private Instant abertoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Status status;

    @Column(name = "resolvido_em")
    private Instant resolvidoEm;

    public IncidenteEntity() {
    }

    public IncidenteEntity(UUID id, ServicoEntity servico, Instant abertoEm, Status status, Instant resolvidoEm) {
        this.id = id;
        this.servico = servico;
        this.abertoEm = abertoEm;
        this.status = status;
        this.resolvidoEm = resolvidoEm;
    }

    public UUID getId() {
        return id;
    }

    public ServicoEntity getServico() {
        return servico;
    }

    public Instant getAbertoEm() {
        return abertoEm;
    }

    public Status getStatus() {
        return status;
    }

    public Instant getResolvidoEm() {
        return resolvidoEm;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setServico(ServicoEntity servico) {
        this.servico = servico;
    }

    public void setAbertoEm(Instant abertoEm) {
        this.abertoEm = abertoEm;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setResolvidoEm(Instant resolvidoEm) {
        this.resolvidoEm = resolvidoEm;
    }
}
