package com.marcelo.vigia.infra.persistence;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "servico")
public class ServicoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String url;

    @Column(name = "intervalo_segundos", nullable = false)
    private int intervaloSegundos;

    @Column(nullable = false)
    private boolean ativo = true;

    @OneToMany(mappedBy = "servico", fetch = FetchType.LAZY)
    private List<IncidenteEntity> incidentes = new ArrayList<>();

    public ServicoEntity() {
    }

    public ServicoEntity(UUID id, String nome, String url, int intervaloSegundos, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.url = url;
        this.intervaloSegundos = intervaloSegundos;
        this.ativo = ativo;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getIntervaloSegundos() {
        return intervaloSegundos;
    }

    public void setIntervaloSegundos(int intervaloSegundos) {
        this.intervaloSegundos = intervaloSegundos;
    }

    public List<IncidenteEntity> getIncidentes() {
        return incidentes;
    }

    public void setIncidentes(List<IncidenteEntity> incidentes) {
        this.incidentes = incidentes;
    }
}
