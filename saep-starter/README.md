# SAEP Starter — Biblioteca Escolar

Sistema CRUD completo de **biblioteca escolar** (alunos, livros e empréstimos) feito para
treinar a prova prática do SAEP/SENAI. A estrutura é propositalmente simples para você
conseguir **adaptar para outro tema** (clientes, produtos, pedidos...) em poucos minutos.
Veja o manual: [`ADAPTACAO_RAPIDA.md`](ADAPTACAO_RAPIDA.md).

## Tecnologias

| Item | Versão / uso |
|---|---|
| Java | 21 |
| Spring Boot | **4.2.0** (lançada em 19/11/2026) |
| Build | Maven |
| Banco | MySQL 8 |
| Web | Spring MVC + Thymeleaf (formulários HTML, sem API REST) |
| Persistência | Spring Data JPA (Hibernate) |
| Segurança | Spring Security (login, BCrypt, CSRF) |
| Validação | Bean Validation (`@NotBlank`, `@Email`, `@Min`...) |
| Interface | HTML5, CSS3, Bootstrap 5.3 (**arquivos locais**, funciona sem internet), JS puro |

## Pré-requisitos

1. **JDK 21** (`java -version` deve mostrar 21).
2. **Maven 3.9+** (`mvn -v`) — ou uma IDE com Maven embutido (IntelliJ, Eclipse/STS, VS Code + Extension Pack for Java).
3. **MySQL 8** em execução na porta 3306.
4. Internet **na primeira execução** (o Maven baixa as dependências). Depois funciona offline.

## Configuração do MySQL

Você **não precisa criar o banco nem as tabelas**: a URL tem `createDatabaseIfNotExist=true`
e o `schema.sql` cria as tabelas na inicialização. Só precisa informar usuário e senha.

Edite `src/main/resources/application.properties`:

```properties
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:root}
```

ou defina variáveis de ambiente (sem mexer no arquivo):

```bash
# Linux/macOS
export DB_USER=root DB_PASSWORD=sua_senha
# Windows (PowerShell)
$env:DB_USER="root"; $env:DB_PASSWORD="sua_senha"
```

Se preferir criar manualmente: `CREATE DATABASE saep_biblioteca CHARACTER SET utf8mb4;`

## Como executar

```bash
mvn spring-boot:run          # sobe em http://localhost:8080
mvn test                     # testes das regras de negócio (não precisam de MySQL)
mvn clean package            # gera target/saep-starter-1.0.0.jar
java -jar target/saep-starter-1.0.0.jar
```

Na IDE: abra a pasta como projeto Maven e execute a classe `SaepStarterApplication`.

## Credenciais de teste

| Usuário | Senha | Perfil |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `bibliotecario` | `biblio123` | USER |

(As senhas ficam no banco como hash BCrypt. O usuário `inativo` existe só para demonstrar bloqueio de conta desativada.)

## Funcionalidades

- **Login/logout** com Spring Security; todas as páginas internas exigem autenticação; sessão expira em 30 min.
- **Dashboard** com indicadores reais do banco: alunos, livros, empréstimos ativos e atrasados.
- **Alunos**: listar, cadastrar, editar, excluir, buscar (nome/matrícula/e-mail), ordenar clicando nas colunas.
  Matrícula e e-mail únicos. Excluir: bloqueado se há empréstimo ativo; se só há histórico, o aluno é **desativado**.
- **Livros**: CRUD, busca (título/autor/ISBN), ordenação, ISBN único. A quantidade disponível é calculada
  (`total − emprestados`) e nunca fica negativa nem acima do total.
- **Empréstimos**: registrar (aluno + livro cadastrados), devolver, alterar data de devolução prevista,
  filtrar (todos/ativos/atrasados/concluídos), excluir. Lista ordenada pela devolução prevista.
  Cada operação é **transacional** (empréstimo + estoque gravam juntos ou nada é gravado).

## Estrutura de pastas

```
saep-starter/
├── pom.xml
├── README.md · DOCUMENTACAO.md · DER.md · ADAPTACAO_RAPIDA.md
└── src/
    ├── main/java/com/saep/starter/
    │   ├── SaepStarterApplication.java
    │   ├── config/        SecurityConfig, UsuarioDetailsService
    │   ├── controller/    Home, Aluno, Livro, Emprestimo, GlobalControllerAdvice
    │   ├── entity/        Usuario, Aluno, Livro, Emprestimo
    │   ├── repository/    um por entidade (Spring Data JPA)
    │   ├── service/       EmprestimoService (regras transacionais)
    │   ├── dto/           EmprestimoForm
    │   └── exception/     RegraNegocioException
    ├── main/resources/
    │   ├── application.properties
    │   ├── schema.sql · data.sql
    │   ├── static/css (bootstrap + style.css) · static/js (bootstrap + app.js)
    │   └── templates/     login, dashboard, fragments/layout, alunos/, livros/, emprestimos/
    └── test/java/.../service/EmprestimoServiceTest.java
```

## O que foi verificado (e o que NÃO foi)

Este projeto foi gerado em um ambiente **sem acesso ao Maven Central**, então **não foi compilado
nem executado com Spring Boot**. Verificações realmente feitas:

- ✅ `schema.sql` e `data.sql` executados **duas vezes seguidas** em MariaDB 10.11 (sem erro, sem duplicar dados).
- ✅ Dados coerentes: `quantidade_disponivel = quantidade − empréstimos ativos` em todos os livros.
- ✅ Restrições do banco testadas e funcionando: CHECK de quantidade/disponível/datas, FK, UNIQUE.
- ✅ Todos os `.java` passam na análise **sintática** do `javac` (sem as dependências do Spring).
- ✅ Os 10 templates HTML têm tags balanceadas.
- ❌ Não executado: compilação Maven, `mvn test`, subida da aplicação, login e telas no navegador, MySQL 8 real.

**Faça isto antes de confiar:** rode `mvn test` e `mvn spring-boot:run` e percorra o roteiro abaixo.
Se algo falhar, anote a mensagem de erro — a tabela de erros comuns em `ADAPTACAO_RAPIDA.md` cobre os casos mais prováveis.

### Roteiro de teste manual (5 minutos)

1. Abrir `http://localhost:8080` → deve redirecionar para o login. Tentar `/alunos` sem login → volta ao login.
2. Entrar com `admin / admin123` → dashboard com 4 alunos, 4 livros, 3 ativos, 1 atrasado.
3. Alunos: buscar "ana"; ordenar por nome; cadastrar com matrícula repetida (deve dar erro); editar; tentar excluir a Ana (tem empréstimo ativo → bloqueia).
4. Livros: editar "Código Limpo" tentando quantidade 1 (deve recusar: 2 estão emprestados).
5. Empréstimos: novo empréstimo; "Código Limpo" não aparece na lista (sem exemplar). Devolver o empréstimo atrasado → livro volta a ter disponível; tentar devolver de novo não é possível (botão some).
6. Alterar prazo com data anterior ao empréstimo → mensagem de erro.
7. Sair → login com mensagem de logout.

## Solução de problemas comuns

| Sintoma | Causa provável / solução |
|---|---|
| `Access denied for user 'root'` | Usuário/senha do MySQL errados → ajuste `DB_USER`/`DB_PASSWORD`. |
| `Communications link failure` | MySQL parado ou porta diferente de 3306. |
| `Port 8080 was already in use` | Mude `server.port` no `application.properties`. |
| Alterei o `schema.sql` e nada mudou | `CREATE TABLE IF NOT EXISTS` **não altera** tabela já existente. Rode `DROP DATABASE saep_biblioteca;` e suba de novo. |
| Login não aceita a senha | O hash do `data.sql` só é inserido se o usuário não existir. `DROP DATABASE` e reinicie. |
| `Unknown column 'quantidadeDisponivel'` | Na SQL use snake_case: `quantidade_disponivel`. |
| Erro de compilação de import `jakarta...` | Verifique o Java 21 e o Spring Boot 4.x no `pom.xml`. |
| Spring Boot 4.2.0 não resolve | Troque a versão do `<parent>` por outra 4.x estável (ex.: 4.1.3). |
| Caracteres estranhos (acentos) | Mantenha os arquivos em UTF-8; a conexão já usa UTF-8. |
