create table livro (
    id bigserial primary key,
    titulo varchar(200) not null,
    autor varchar(150) not null,
    isbn varchar(20) not null unique,
    ano_publicacao integer,
    categoria varchar(80)
);

create table exemplar (
    id bigserial primary key,
    livro_id bigint not null references livro (id),
    codigo_tombo varchar(30) not null unique,
    status varchar(20) not null default 'DISPONIVEL'
);