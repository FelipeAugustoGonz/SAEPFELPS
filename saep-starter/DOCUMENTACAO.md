# Documentação do Sistema — Biblioteca Escolar

## 1. Descrição

Aplicação web para controlar o acervo de uma biblioteca escolar: cadastro de alunos e livros e
controle de empréstimos e devoluções, com acesso restrito a usuários autenticados.
Arquitetura **MVC monolítica**: navegador → Controller → (Service) → Repository → MySQL, com
páginas HTML renderizadas no servidor pelo Thymeleaf.

## 2. Requisitos funcionais

| ID | Requisito |
|---|---|
| RF01 | O sistema deve autenticar usuários por usuário e senha e permitir sair (logout). |
| RF02 | O sistema deve bloquear o acesso às páginas internas para quem não está autenticado. |
| RF03 | O sistema deve exibir dashboard com nome do usuário e indicadores (alunos, livros, empréstimos ativos e atrasados). |
| RF04 | O sistema deve permitir cadastrar, listar, editar e excluir alunos. |
| RF05 | O sistema deve permitir buscar alunos por nome, matrícula ou e-mail. |
| RF06 | O sistema deve permitir cadastrar, listar, editar e excluir livros. |
| RF07 | O sistema deve permitir buscar livros por título, autor ou ISBN e consultar a disponibilidade. |
| RF08 | O sistema deve registrar empréstimos escolhendo um aluno e um livro cadastrados. |
| RF09 | O sistema deve registrar a devolução de um empréstimo. |
| RF10 | O sistema deve permitir alterar a data de devolução prevista de empréstimos ativos. |
| RF11 | O sistema deve listar empréstimos (todos, ativos, concluídos, atrasados) ordenados por data de devolução prevista. |
| RF12 | O sistema deve permitir ordenar as listagens de alunos e livros por coluna. |
| RF13 | O sistema deve exibir mensagens de sucesso, erro e validação. |

## 3. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF01 | Senhas armazenadas somente como hash BCrypt. |
| RNF02 | Proteção CSRF em todos os formulários POST (padrão do Spring Security). |
| RNF03 | Consultas via JPA/parâmetros (sem concatenar SQL) — proteção contra SQL Injection. |
| RNF04 | Campos validados no servidor (Bean Validation) e restrições de integridade no banco. |
| RNF05 | Operações que alteram empréstimo e estoque são transacionais. |
| RNF06 | Interface responsiva (Bootstrap 5) e funcional sem internet (arquivos locais). |
| RNF07 | Execução local a partir da IDE ou do terminal, sem Docker. |
| RNF08 | Dados pessoais mínimos na dashboard; telefone mascarado nas listagens. |
| RNF09 | Sessão expira após 30 minutos de inatividade. |

## 4. Fluxo de uso

1. O usuário acessa o sistema e faz **login**.
2. Na **dashboard** vê os indicadores e o menu lateral.
3. Cadastra **alunos** e **livros** (módulos próprios).
4. Em **Empréstimos → Novo empréstimo**, escolhe aluno ativo, livro disponível e as datas. O estoque do livro diminui.
5. Quando o livro volta, clica em **Devolver**: o status vira DEVOLVIDO, a data real é gravada e o estoque aumenta.
6. Se precisar de mais prazo, usa **Alterar prazo** (não é devolução).
7. Encerra com **Sair**.

## 5. Regras de negócio

| ID | Regra |
|---|---|
| RN01 | Todo empréstimo tem um aluno e um livro existentes. |
| RN02 | Não se empresta livro sem exemplar disponível (`quantidade_disponivel > 0`). |
| RN03 | Ao registrar empréstimo, a disponibilidade diminui 1; ao devolver, aumenta 1. |
| RN04 | Não existe devolução duplicada (só empréstimos ATIVO podem ser devolvidos). |
| RN05 | A devolução prevista não pode ser anterior à data do empréstimo (no cadastro e na alteração do prazo). |
| RN06 | A disponibilidade nunca é negativa nem maior que a quantidade total. |
| RN07 | Alterar a quantidade total de um livro recalcula a disponibilidade; não aceita total menor que os exemplares emprestados. |
| RN08 | Aluno inativo não pode pegar livros. |
| RN09 | Um aluno não pode ter dois empréstimos ativos do mesmo livro. |
| RN10 | Matrícula e e-mail de aluno são únicos; ISBN de livro é único. |
| RN11 | Aluno com empréstimo ativo não pode ser excluído; com apenas histórico, é desativado (preserva o histórico). |
| RN12 | Livro com empréstimo ativo ou com histórico não pode ser excluído (para retirar de circulação, quantidade = 0). |
| RN13 | Empréstimo está **atrasado** quando ATIVO e a devolução prevista é anterior a hoje (calculado, não gravado). |
| RN14 | Excluir um empréstimo ainda ativo devolve o exemplar ao estoque. |

## 6. Entidades

**Usuario** — `id`, `nome`, `username` (único), `password` (hash BCrypt), `role`, `ativo`.

**Aluno** — `id`, `nome`, `matricula` (única), `email` (único), `telefone` (opcional), `ativo`.

**Livro** — `id`, `titulo`, `autor`, `isbn` (único), `categoria`, `quantidade`, `quantidadeDisponivel` (coluna `quantidade_disponivel`).

**Emprestimo** — `id`, `aluno` (FK), `livro` (FK), `dataEmprestimo`, `dataDevolucaoPrevista`,
`dataDevolucaoReal` (nula até devolver), `status` (`ATIVO` | `DEVOLVIDO`).

> Colunas no MySQL ficam em snake_case (o Spring converte `dataEmprestimo` → `data_emprestimo`).

## 7. Relacionamentos

- `Emprestimo` **N—1** `Aluno` (`@ManyToOne`, coluna `aluno_id`, obrigatória).
- `Emprestimo` **N—1** `Livro` (`@ManyToOne`, coluna `livro_id`, obrigatória).
- `Aluno` **N—N** `Livro` através de `Emprestimo`.
- Os relacionamentos são `LAZY`; as listagens usam `JOIN FETCH` para carregar aluno e livro numa só consulta.

Veja o diagrama em [`DER.md`](DER.md).

## 8. Módulos

| Módulo | Rotas | Observações |
|---|---|---|
| Autenticação | `GET /login`, `POST /login`, `POST /logout` | Formulário próprio, BCrypt, mensagens de erro/saída/sessão expirada. |
| Dashboard | `GET /dashboard` | Indicadores via `count()` no banco. |
| Alunos | `GET /alunos`, `/alunos/novo`, `/alunos/{id}/editar`, `POST /alunos/salvar`, `POST /alunos/{id}/excluir` | Busca `?q=`, ordenação `?ordem=&dir=`. |
| Livros | `GET /livros`, `/livros/novo`, `/livros/{id}/editar`, `POST /livros/salvar`, `POST /livros/{id}/excluir` | Idem. |
| Empréstimos | `GET /emprestimos?filtro=`, `/emprestimos/novo`, `POST /emprestimos/salvar`, `GET/POST /emprestimos/{id}/previsao`, `POST /emprestimos/{id}/devolver`, `POST /emprestimos/{id}/excluir` | Regras em `EmprestimoService`. |

## 9. Segurança

- Spring Security: tudo exige login, exceto `/login`, `/css/**`, `/js/**`, `/error`.
- `BCryptPasswordEncoder` para verificar senhas; `UsuarioDetailsService` lê a tabela `usuarios`; usuário com `ativo = false` não consegue entrar.
- CSRF ligado: formulários usam `th:action`, que inclui o token automaticamente. Logout é `POST`.
- Ordenação aceita apenas colunas de uma lista permitida (evita campos arbitrários).
- Trava pessimista (`PESSIMISTIC_WRITE`) na linha do livro ao emprestar/devolver, evitando que dois usuários peguem o último exemplar ao mesmo tempo.
