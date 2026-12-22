create table usuario(
    id bigserial primary key,
    nome varchar(150) not null,
    email varchar(150) not null unique,
    tipo varchar(20) not null default 'LEITOR',
    ativo boolean not null default true
);