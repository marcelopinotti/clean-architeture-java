DROP TABLE resultado;

ALTER TABLE servico ADD COLUMN ativo boolean not null default true;
