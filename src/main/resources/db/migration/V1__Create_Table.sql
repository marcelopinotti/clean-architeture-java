-- criação das tabelas

CREATE table servico (
    id uuid primary key,
    nome varchar(255) not null,
    url varchar(255) not null,
    intervalo_segundos int not null
);

CREATE table verificacao (
    id uuid primary key,
    servico_id uuid not null references servico(id),
    momento timestamp not null,
    sucesso boolean not null,
    tempo_resposta_ms bigint not null
);

CREATE table resultado (
    id uuid primary key,
    servico_id uuid not null references servico(id),
    momento timestamp not null,
    sucesso boolean not null,
    tempo_resposta_ms bigint not null
);