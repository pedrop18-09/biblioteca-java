create table reserva(
    id bigserial primary key,
    usuario_id bigint not null REFERENCES usuario(id),
    livro_id bigint not null REFERENCES livro(id),
    exemplar_id bigint REFERENCES exemplar(id),
    data_reserva timestamp not null,
    data_limite_retirada date,
    status varchar(20) not null default 'NA_FILA'
);