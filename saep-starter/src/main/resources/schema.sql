-- ============================================================
-- SAEP Starter - criação das tabelas (MySQL 8)
-- Idempotente: CREATE TABLE IF NOT EXISTS (não apaga dados).
-- Para recomeçar do zero:  DROP DATABASE saep_biblioteca;
-- Convenção: o Hibernate converte camelCase -> snake_case
--   quantidadeDisponivel  ->  quantidade_disponivel
-- ============================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    nome      VARCHAR(100) NOT NULL,
    username  VARCHAR(50)  NOT NULL,
    password  VARCHAR(100) NOT NULL,   -- hash BCrypt, nunca texto puro
    role      VARCHAR(30)  NOT NULL,
    ativo     BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS alunos (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(100) NOT NULL,
    matricula  VARCHAR(20)  NOT NULL,
    email      VARCHAR(120) NOT NULL,
    telefone   VARCHAR(20)  NULL,
    ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uk_alunos_matricula UNIQUE (matricula),
    CONSTRAINT uk_alunos_email     UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS livros (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    titulo                VARCHAR(150) NOT NULL,
    autor                 VARCHAR(100) NOT NULL,
    isbn                  VARCHAR(20)  NOT NULL,
    categoria             VARCHAR(60)  NOT NULL,
    quantidade            INT          NOT NULL,
    quantidade_disponivel INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_livros_isbn UNIQUE (isbn),
    CONSTRAINT ck_livros_quantidade CHECK (quantidade >= 0),
    CONSTRAINT ck_livros_disponivel CHECK (quantidade_disponivel >= 0 AND quantidade_disponivel <= quantidade)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS emprestimos (
    id                       BIGINT      NOT NULL AUTO_INCREMENT,
    aluno_id                 BIGINT      NOT NULL,
    livro_id                 BIGINT      NOT NULL,
    data_emprestimo          DATE        NOT NULL,
    data_devolucao_prevista  DATE        NOT NULL,
    data_devolucao_real      DATE        NULL,
    status                   VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_emprestimos_aluno FOREIGN KEY (aluno_id) REFERENCES alunos (id) ON DELETE RESTRICT,
    CONSTRAINT fk_emprestimos_livro FOREIGN KEY (livro_id) REFERENCES livros (id) ON DELETE RESTRICT,
    CONSTRAINT ck_emprestimos_status CHECK (status IN ('ATIVO', 'DEVOLVIDO')),
    CONSTRAINT ck_emprestimos_datas  CHECK (data_devolucao_prevista >= data_emprestimo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
