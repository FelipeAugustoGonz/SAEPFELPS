# Diagrama Entidade-Relacionamento

Renderiza no GitHub, VS Code (extensão Markdown Preview Mermaid), IntelliJ e em <https://mermaid.live>.

```mermaid
erDiagram
    USUARIOS {
        BIGINT id PK
        VARCHAR nome
        VARCHAR username UK
        VARCHAR password "hash BCrypt"
        VARCHAR role
        BOOLEAN ativo
    }

    ALUNOS ||--o{ EMPRESTIMOS : "realiza"
    LIVROS ||--o{ EMPRESTIMOS : "e emprestado em"

    ALUNOS {
        BIGINT id PK
        VARCHAR nome
        VARCHAR matricula UK
        VARCHAR email UK
        VARCHAR telefone "opcional"
        BOOLEAN ativo
    }

    LIVROS {
        BIGINT id PK
        VARCHAR titulo
        VARCHAR autor
        VARCHAR isbn UK
        VARCHAR categoria
        INT quantidade
        INT quantidade_disponivel
    }

    EMPRESTIMOS {
        BIGINT id PK
        BIGINT aluno_id FK
        BIGINT livro_id FK
        DATE data_emprestimo
        DATE data_devolucao_prevista
        DATE data_devolucao_real "nulo ate devolver"
        VARCHAR status "ATIVO ou DEVOLVIDO"
    }
```

## Cardinalidades

| Relacionamento | Cardinalidade | Leitura |
|---|---|---|
| Aluno — Empréstimo | 1 : N | Um aluno realiza **zero ou vários** empréstimos; cada empréstimo pertence a **exatamente um** aluno. |
| Livro — Empréstimo | 1 : N | Um livro aparece em **zero ou vários** empréstimos; cada empréstimo é de **exatamente um** livro. |
| Aluno — Livro | N : N | Resolvido pela tabela associativa **emprestimos** (que ainda guarda datas e status). |
| Usuário | — | Entidade de autenticação; não se relaciona com as demais (não há "quem registrou" no escopo). |

## Integridade (no banco)

- FKs com `ON DELETE RESTRICT`: não é possível apagar aluno/livro que tenha empréstimos.
- `CHECK (quantidade >= 0)` e `CHECK (quantidade_disponivel BETWEEN 0 AND quantidade)`.
- `CHECK (data_devolucao_prevista >= data_emprestimo)` e `CHECK (status IN ('ATIVO','DEVOLVIDO'))`.
- `UNIQUE`: `usuarios.username`, `alunos.matricula`, `alunos.email`, `livros.isbn`.
