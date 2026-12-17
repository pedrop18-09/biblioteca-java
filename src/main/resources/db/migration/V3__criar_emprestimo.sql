create table emprestimo(
    id bigserial primary key,
    usuario_id BIGINT NOT NULL REFERENCES usuario(id),
    exemplar_id bigint not null REFERENCES exemplar(id),
    data_emprestimo date not null,
    data_prevista_devolucao date not null,
    data_devolucao date,
    status varchar(20) not null default 'ATIVO'
);