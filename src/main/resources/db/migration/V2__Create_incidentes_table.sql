CREATE TABLE incidentes (
    id uuid primary key,
    servico_id uuid not null references servico(id),
    aberto_em timestamp not null,
    status varchar(32) not null,
    resolvido_em timestamp null,
    INDEX idx_incidentes_servico_status_aberto (servico_id, status, aberto_em)
);
