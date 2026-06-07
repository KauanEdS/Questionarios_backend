CREATE TABLE IF NOT EXISTS tb_aluno (
    id bigint not null auto_increment,
    email varchar(255) not null,
    matricula varchar(255) not null,
    nome varchar(255) not null,
    primary key (id),
    unique key UK_tb_aluno_email (email),
    unique key UK_tb_aluno_matricula (matricula)
);

CREATE TABLE IF NOT EXISTS tb_professor (
    id bigint not null auto_increment,
    email varchar(255) not null,
    nome varchar(255) not null,
    senha varchar(255) not null,
    primary key (id),
    unique key UK_tb_professor_email (email)
);

CREATE TABLE IF NOT EXISTS tb_questionario (
    id bigint not null auto_increment,
    data_criacao datetime(6) not null,
    descricao text,
    tempo_validade_token_em_minutos integer not null,
    titulo varchar(255) not null,
    professor_id bigint not null,
    primary key (id),
    constraint FK_tb_questionario_professor foreign key (professor_id) references tb_professor (id)
);

CREATE TABLE IF NOT EXISTS tb_pergunta (
    id bigint not null auto_increment,
    enunciado text not null,
    pontuacao decimal(10,2) not null,
    tipo enum('OBJETIVA') not null,
    questionario_id bigint not null,
    primary key (id),
    constraint FK_tb_pergunta_questionario foreign key (questionario_id) references tb_questionario (id)
);

CREATE TABLE IF NOT EXISTS tb_alternativa (
    id bigint not null auto_increment,
    correta bit(1) not null,
    texto text not null,
    pergunta_id bigint not null,
    primary key (id),
    constraint FK_tb_alternativa_pergunta foreign key (pergunta_id) references tb_pergunta (id)
);

CREATE TABLE IF NOT EXISTS tb_token_acesso (
    id bigint not null auto_increment,
    data_expiracao datetime(6) not null,
    token varchar(255) not null,
    usado bit(1) not null,
    aluno_id bigint not null,
    questionario_id bigint not null,
    primary key (id),
    unique key UK_tb_token_acesso_token (token),
    constraint FK_tb_token_acesso_aluno foreign key (aluno_id) references tb_aluno (id),
    constraint FK_tb_token_acesso_questionario foreign key (questionario_id) references tb_questionario (id)
);

CREATE TABLE IF NOT EXISTS tb_resposta_aluno (
    id bigint not null auto_increment,
    correta bit(1) not null,
    alternativa_id bigint not null,
    aluno_id bigint not null,
    pergunta_id bigint not null,
    questionario_id bigint not null,
    token_acesso_id bigint not null,
    primary key (id),
    constraint FK_tb_resposta_aluno_alternativa foreign key (alternativa_id) references tb_alternativa (id),
    constraint FK_tb_resposta_aluno_aluno foreign key (aluno_id) references tb_aluno (id),
    constraint FK_tb_resposta_aluno_pergunta foreign key (pergunta_id) references tb_pergunta (id),
    constraint FK_tb_resposta_aluno_questionario foreign key (questionario_id) references tb_questionario (id),
    constraint FK_tb_resposta_aluno_token_acesso foreign key (token_acesso_id) references tb_token_acesso (id)
);
