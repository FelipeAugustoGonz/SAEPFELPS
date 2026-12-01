# ADAPTAÇÃO RÁPIDA — como transformar este CRUD em outro tema na prova

> Regra de ouro: **faça o mínimo que funciona primeiro** (1 entidade, listar + cadastrar),
> teste, e só depois acrescente busca, validações e relacionamentos.
> Todos os trechos abaixo são do projeto real; troque só os nomes.

---

## 0. Mapa: o que existe para CADA entidade

Para o tema **Aluno** existem estes 6 pontos. Para uma entidade nova, você cria os mesmos 6:

| # | Arquivo | Para quê |
|---|---|---|
| 1 | `entity/Aluno.java` | Campos + validações + mapeamento da tabela |
| 2 | `repository/AlunoRepository.java` | Acesso ao banco (salvar, buscar, contar) |
| 3 | `controller/AlunoController.java` | Rotas: listar, novo, editar, salvar, excluir |
| 4 | `templates/alunos/listar.html` | Tabela + busca |
| 5 | `templates/alunos/formulario.html` | Formulário (serve para cadastrar e editar) |
| 6 | `schema.sql` (+ `data.sql`) | Tabela e dados iniciais |

E mais **2 lugares de "cola"**: o menu (`fragments/layout.html`) e, se quiser, o `dashboard`.

**Atalho n.º 1:** copie a pasta/arquivos de `Aluno` e renomeie. É muito mais rápido do que escrever do zero.

---

## 1. Checklist de 15 minutos (Aluno → Cliente)

1. **Renomear na IDE** (IntelliJ: `Shift+F6` na classe; Eclipse: `Alt+Shift+R`) `Aluno` → `Cliente`.
   Isso renomeia a classe, os usos e o arquivo `.java`. Faça o mesmo com `AlunoRepository` e `AlunoController`.
2. Em `Cliente.java`: `@Table(name = "alunos")` → `@Table(name = "clientes")` e ajuste os campos (seção 3).
3. **Renomear a pasta** `templates/alunos` → `templates/clientes` e trocar nos HTMLs (Localizar/Substituir **no projeto todo**, `Ctrl+Shift+R`):
   - `/alunos` → `/clientes`
   - `alunos/` → `clientes/`
   - `${aluno` → `${cliente`, `th:object="${aluno}"` → `th:object="${cliente}"`
   - `${alunos}` → `${clientes}`, `a : ${alunos}` → `c : ${clientes}`
   - Títulos/textos: "Aluno(s)" → "Cliente(s)"
4. No `ClienteController`: troque `"alunos/listar"`, `"alunos/formulario"`, `"redirect:/alunos"`, `@RequestMapping("/alunos")`, e os nomes de atributos do model (`"aluno"` → `"cliente"`, `"alunos"` → `"clientes"`).
5. **SQL**: em `schema.sql` renomeie a tabela e as colunas; em `data.sql` ajuste o `INSERT`. Depois **`DROP DATABASE saep_biblioteca;`** (veja a armadilha na seção 9).
6. Menu: em `fragments/layout.html` troque o link `Alunos` → `Clientes` (seção 7).
7. Suba, entre com `admin / admin123` e teste: cadastrar → editar → excluir → buscar.

> Se o nome do banco for outro na prova, mude **só** `spring.datasource.url` (`...3306/NOVO_NOME?...`).

---

## 2. Receita: criar uma ENTITY nova do zero

Exemplo: `Produto` (nome, descrição, preço, estoque).

```java
package com.saep.starter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produtos")                       // nome da TABELA no MySQL
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // AUTO_INCREMENT
    private Long id;

    @NotBlank(message = "Informe o nome.")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nome;

    @Size(max = 255)
    private String descricao;                               // opcional

    @NotNull(message = "Informe o preço.")
    @DecimalMin(value = "0.0", message = "O preço não pode ser negativo.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @NotNull(message = "Informe o estoque.")
    @Min(value = 0, message = "O estoque não pode ser negativo.")
    @Column(nullable = false)
    private Integer estoque;

    // Gere getters e setters (IntelliJ: Alt+Insert / Eclipse: botão direito > Source > Generate)
}
```

Pontos de atenção:
- **Sem getter/setter o Thymeleaf e o formulário quebram** (`Property or field 'x' cannot be found`).
- Nome do campo `precoUnitario` vira coluna `preco_unitario` (camelCase → snake_case).
- `Integer` (não `int`) quando precisa de `@NotNull`; campo numérico vazio vira `null` e a validação avisa.
- Texto: `String` · inteiro: `Integer` · dinheiro: `BigDecimal` · data: `LocalDate` · sim/não: `boolean`.

---

## 3. Receita: alterar CAMPOS de uma entidade existente

Exemplo: no `Cliente`, trocar `matricula` por `cpf` e adicionar `cidade`.

**3.1 Entity**
```java
@NotBlank(message = "Informe o CPF.")
@Size(max = 14)
@Column(nullable = false, unique = true, length = 14)
private String cpf;                    // era "matricula"

@Size(max = 60)
private String cidade;                 // novo campo (opcional)
// + getters/setters (getCpf, setCpf, getCidade, setCidade)
```

**3.2 Tabela** (`schema.sql`):
```sql
cpf     VARCHAR(14) NOT NULL,
cidade  VARCHAR(60) NULL,
...
CONSTRAINT uk_clientes_cpf UNIQUE (cpf)
```

**3.3 Formulário** (`formulario.html`) — copie o bloco de um campo e troque o nome:
```html
<div class="mb-3">
    <label for="cidade" class="form-label">Cidade</label>
    <input type="text" id="cidade" th:field="*{cidade}" class="form-control"
           th:classappend="${#fields.hasErrors('cidade')} ? 'is-invalid'">
    <div class="invalid-feedback" th:errors="*{cidade}">Erro</div>
</div>
```

**3.4 Listagem** (`listar.html`): uma coluna no `<thead>` e uma no `<tbody>`:
```html
<th>Cidade</th>                       <!-- thead -->
<td th:text="${c.cidade}">cidade</td> <!-- tbody -->
```

**3.5 Repository**: se a busca usava `matricula`, troque por `cpf` (seção 5).
**3.6 Controller**: troque `findByMatriculaIgnoreCase` → `findByCpfIgnoreCase` e `getMatricula()` → `getCpf()`; no `rejectValue("matricula", ...)` troque o nome do campo.
**3.7 Ordenação**: atualize o `Set.of("id","nome",...)` (`CAMPOS_ORDENAVEIS`) com os novos nomes de campo.
**3.8 data.sql**: ajuste o `INSERT`.

---

## 4. Receita: Repository

```java
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
```
Isso já dá `save`, `findAll`, `findById`, `deleteById`, `count`. Nada mais é obrigatório.

Consultas por **nome do método** (o Spring monta o SQL):
```java
Optional<Aluno> findByEmailIgnoreCase(String email);        // WHERE lower(email) = lower(?)
List<Aluno> findByAtivoTrueOrderByNomeAsc();                // WHERE ativo = true ORDER BY nome
boolean existsByAlunoId(Long alunoId);                      // existe algum com aluno.id = ?
long countByStatus(String status);                          // SELECT count(*) WHERE status = ?
List<Livro> findByQuantidadeDisponivelGreaterThanOrderByTituloAsc(int min);
```

---

## 5. Receita: BUSCA

**Repository** (busca em vários campos, com `Sort` para a ordenação):
```java
@Query("select p from Produto p "
     + "where lower(p.nome) like lower(concat('%', :q, '%')) "
     + "   or lower(p.descricao) like lower(concat('%', :q, '%'))")
List<Produto> buscar(@Param("q") String q, Sort sort);
```
Imports: `org.springframework.data.jpa.repository.Query`, `org.springframework.data.repository.query.Param`, `org.springframework.data.domain.Sort`.

**Controller** (`GET /produtos?q=texto`):
```java
@GetMapping
public String listar(@RequestParam(required = false) String q,
                     @RequestParam(defaultValue = "nome") String ordem,
                     @RequestParam(defaultValue = "asc") String dir, Model model) {
    if (!CAMPOS_ORDENAVEIS.contains(ordem)) ordem = "nome";
    dir = "desc".equalsIgnoreCase(dir) ? "desc" : "asc";
    Sort sort = Sort.by("desc".equals(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, ordem);

    List<Produto> produtos = (q == null || q.isBlank())
            ? produtoRepository.findAll(sort)
            : produtoRepository.buscar(q.trim(), sort);

    model.addAttribute("produtos", produtos);
    model.addAttribute("q", q);
    model.addAttribute("ordem", ordem);
    model.addAttribute("dir", dir);
    model.addAttribute("proximaDir", "asc".equals(dir) ? "desc" : "asc");
    return "produtos/listar";
}
```

**HTML** (formulário GET acima da tabela):
```html
<form method="get" th:action="@{/produtos}" class="row g-2 mb-3">
    <div class="col-12 col-md-6">
        <input type="search" name="q" th:value="${q}" class="form-control" placeholder="Buscar...">
    </div>
    <div class="col-auto">
        <button type="submit" class="btn btn-outline-primary">Buscar</button>
        <a th:href="@{/produtos}" class="btn btn-outline-secondary">Limpar</a>
    </div>
</form>
```

---

## 6. Receita: ORDENAÇÃO

**Fixa** (sempre a mesma): no repository
```java
@Query("select e from Emprestimo e join fetch e.aluno join fetch e.livro order by e.dataDevolucaoPrevista asc")
List<Emprestimo> listarTodos();
// ou por nome de método:
List<Produto> findAllByOrderByNomeAsc();
```

**Clicável nas colunas** (já pronto): no `<thead>` use o fragmento
```html
<th th:replace="~{fragments/layout :: ordenavel('Nome','nome','/produtos')}"></th>
```
(`'Nome'` = texto do cabeçalho · `'nome'` = **nome do campo na entity** · `'/produtos'` = rota da listagem).
O controller precisa expor `q`, `ordem`, `dir`, `proximaDir` (código da seção 5).

---

## 7. Receita: CONTROLLER completo + MENU

Copie `AlunoController` e troque os nomes. O esqueleto, para entender:

```java
@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoRepository produtoRepository;
    public ProdutoController(ProdutoRepository produtoRepository) { this.produtoRepository = produtoRepository; }

    @GetMapping                                   // LISTAR   -> GET /produtos
    public String listar(Model model) { ... return "produtos/listar"; }

    @GetMapping("/novo")                          // FORM VAZIO -> GET /produtos/novo
    public String novo(Model model) { model.addAttribute("produto", new Produto()); return "produtos/formulario"; }

    @GetMapping("/{id}/editar")                   // FORM PREENCHIDO -> GET /produtos/5/editar
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Produto> p = produtoRepository.findById(id);
        if (p.isEmpty()) { ra.addFlashAttribute("erro", "Produto não encontrado."); return "redirect:/produtos"; }
        model.addAttribute("produto", p.get());
        return "produtos/formulario";
    }

    @PostMapping("/salvar")                       // CADASTRA (sem id) OU ATUALIZA (com id)
    public String salvar(@Valid @ModelAttribute("produto") Produto produto, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) return "produtos/formulario";     // volta mostrando os erros
        produtoRepository.save(produto);
        ra.addFlashAttribute("sucesso", "Produto salvo com sucesso.");
        return "redirect:/produtos";
    }

    @PostMapping("/{id}/excluir")                 // EXCLUIR
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        produtoRepository.deleteById(id);
        ra.addFlashAttribute("sucesso", "Produto excluído.");
        return "redirect:/produtos";
    }
}
```

**Menu** — em `templates/fragments/layout.html`, dentro do `<ul class="nav ...">`, copie uma linha:
```html
<li><a class="nav-link" th:classappend="${ativo == 'produtos'} ? 'active'" th:href="@{/produtos}">Produtos</a></li>
```
e nas páginas dessa entidade use `sidebar('produtos')`.

**Dashboard** — um card novo é copiar um `<div class="col-6 col-xl-3">` e um `model.addAttribute("totalProdutos", produtoRepository.count());` no `HomeController`.

---

## 8. Receita: FORMULÁRIO Thymeleaf (cadastrar + editar no mesmo arquivo)

```html
<h1 th:text="${produto.id == null} ? 'Novo produto' : 'Editar produto'">Produto</h1>

<form th:action="@{/produtos/salvar}" th:object="${produto}" method="post" novalidate>
    <input type="hidden" th:field="*{id}">           <!-- sem isso a edição vira cadastro! -->

    <div class="mb-3">
        <label for="nome" class="form-label">Nome *</label>
        <input type="text" id="nome" th:field="*{nome}" class="form-control"
               th:classappend="${#fields.hasErrors('nome')} ? 'is-invalid'">
        <div class="invalid-feedback" th:errors="*{nome}">Erro</div>
    </div>

    <div class="mb-3">
        <label for="preco" class="form-label">Preço *</label>
        <input type="number" step="0.01" min="0" id="preco" th:field="*{preco}" class="form-control"
               th:classappend="${#fields.hasErrors('preco')} ? 'is-invalid'">
        <div class="invalid-feedback" th:errors="*{preco}">Erro</div>
    </div>

    <button type="submit" class="btn btn-primary">Salvar</button>
    <a th:href="@{/produtos}" class="btn btn-outline-secondary">Cancelar</a>
</form>
```
Regras: `th:action` (não `action`) para o token CSRF · `th:object` igual ao nome no `model` · `th:field="*{campo}"` gera `id`, `name` e `value`.

Checkbox: `<input type="checkbox" th:field="*{ativo}" class="form-check-input">`.
Data: `<input type="date" th:field="*{data}" ...>` (e `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)` no campo `LocalDate`).

**Botão excluir com confirmação** (na tabela):
```html
<form th:action="@{/produtos/{id}/excluir(id=${p.id})}" method="post" class="d-inline"
      data-confirmar="Deseja realmente excluir este produto?">
    <button type="submit" class="btn btn-sm btn-outline-danger">Excluir</button>
</form>
```

---

## 9. Receita: TABELA SQL (e a armadilha do schema)

```sql
CREATE TABLE IF NOT EXISTS produtos (
    id         BIGINT        NOT NULL AUTO_INCREMENT,
    nome       VARCHAR(100)  NOT NULL,
    descricao  VARCHAR(255)  NULL,
    preco      DECIMAL(10,2) NOT NULL,
    estoque    INT           NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_produtos_estoque CHECK (estoque >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```
Dados iniciais (`data.sql`):
```sql
INSERT IGNORE INTO produtos (id, nome, descricao, preco, estoque) VALUES
 (1, 'Caneta Azul', 'Caixa com 50', 39.90, 10),
 (2, 'Caderno 96 folhas', NULL, 14.50, 25),
 (3, 'Mochila Escolar', 'Reforçada', 129.00, 4);
```

> ⚠️ **ARMADILHA N.º 1 DA PROVA:** `CREATE TABLE IF NOT EXISTS` **não altera** uma tabela que já existe.
> Mudou coluna no `schema.sql` e o erro continua (`Unknown column ...`)? Rode no MySQL
> `DROP DATABASE saep_biblioteca;` e suba a aplicação de novo (ela recria tudo + dados).
> Se o banco da prova tiver outro nome, o `createDatabaseIfNotExist=true` cria o novo sozinho.

Tipos: texto `VARCHAR(n)` · inteiro `INT` · dinheiro `DECIMAL(10,2)` · data `DATE` · sim/não `BOOLEAN` · id `BIGINT AUTO_INCREMENT`.

---

## 10. Receita: RELACIONAMENTO e FK (Emprestimo → Pedido)

Um `Pedido` pertence a um `Cliente` (N:1) e referencia um `Produto` (N:1).

**Entity** (igual ao `Emprestimo`):
```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "cliente_id", nullable = false)      // coluna FK na tabela pedidos
private Cliente cliente;

@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "produto_id", nullable = false)
private Produto produto;
```

**Tabela**:
```sql
CREATE TABLE IF NOT EXISTS pedidos (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    cliente_id   BIGINT      NOT NULL,
    produto_id   BIGINT      NOT NULL,
    quantidade   INT         NOT NULL,
    data_pedido  DATE        NOT NULL,
    status       VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id) ON DELETE RESTRICT,
    CONSTRAINT fk_pedidos_produto FOREIGN KEY (produto_id) REFERENCES produtos (id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```
> A tabela `pedidos` precisa vir **depois** de `clientes` e `produtos` no `schema.sql` (a FK exige que existam).

**DTO do formulário** (o combo envia só o ID):
```java
public class PedidoForm {
    @NotNull(message = "Selecione o cliente.") private Long clienteId;
    @NotNull(message = "Selecione o produto.") private Long produtoId;
    @NotNull @Min(1)                            private Integer quantidade;
    // getters e setters
}
```

**Combos no HTML** (listas vêm do controller):
```html
<select id="clienteId" th:field="*{clienteId}" class="form-select"
        th:classappend="${#fields.hasErrors('clienteId')} ? 'is-invalid'">
    <option value="">Selecione...</option>
    <option th:each="c : ${clientes}" th:value="${c.id}" th:text="${c.nome}">Cliente</option>
</select>
<div class="invalid-feedback" th:errors="*{clienteId}">Erro</div>
```
```java
model.addAttribute("clientes", clienteRepository.findAll(Sort.by("nome")));
model.addAttribute("produtos", produtoRepository.findByEstoqueGreaterThanOrderByNomeAsc(0));
```

**Mostrar dados do relacionado na tabela**: `<td th:text="${p.cliente.nome}">` e `<td th:text="${p.produto.nome}">`.
Para evitar consultas extras, no repository use `join fetch`:
```java
@Query("select p from Pedido p join fetch p.cliente join fetch p.produto order by p.dataPedido desc")
List<Pedido> listarTodos();
```

**Service transacional** (o mesmo padrão do `EmprestimoService.registrar`):
```java
@Transactional
public Pedido registrar(PedidoForm form) {
    Cliente cliente = clienteRepository.findById(form.getClienteId())
            .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado."));
    Produto produto = produtoRepository.findById(form.getProdutoId())
            .orElseThrow(() -> new RegraNegocioException("Produto não encontrado."));

    if (produto.getEstoque() < form.getQuantidade())
        throw new RegraNegocioException("Estoque insuficiente. Disponível: " + produto.getEstoque());

    produto.setEstoque(produto.getEstoque() - form.getQuantidade());   // baixa o estoque (salvo junto)

    Pedido pedido = new Pedido();
    pedido.setCliente(cliente);
    pedido.setProduto(produto);
    pedido.setQuantidade(form.getQuantidade());
    pedido.setDataPedido(LocalDate.now());
    pedido.setStatus("ABERTO");
    return pedidoRepository.save(pedido);
}
```
E no controller: `try { service.registrar(form); ... } catch (RegraNegocioException e) { model.addAttribute("erro", e.getMessage()); ... }`
(copie de `EmprestimoController.salvar`).

**Proteger exclusão de quem tem registros ligados** (padrão do `AlunoController.excluir`):
```java
if (pedidoRepository.existsByClienteId(id)) {
    ra.addFlashAttribute("erro", "Não é possível excluir: o cliente possui pedidos.");
} else {
    clienteRepository.deleteById(id);
}
```
(precisa de `boolean existsByClienteId(Long clienteId);` no `PedidoRepository`).

---

## 11. Receita: VALIDAÇÃO

**Na entity** (anotações): `@NotBlank` (texto) · `@NotNull` (objeto/número) · `@Size(max=..)` · `@Email` ·
`@Min(0)` / `@Max(..)` · `@DecimalMin("0.0")` · `@Pattern(regexp="\\d{11}", message="CPF: 11 dígitos")` · `@Past` / `@Future` (datas).

**No controller** (`@Valid` + `BindingResult` **logo depois** do objeto):
```java
public String salvar(@Valid @ModelAttribute("produto") Produto produto, BindingResult result, ...) {
    if (result.hasErrors()) return "produtos/formulario";
```

**Regra extra / duplicidade** (acrescente erro ao campo):
```java
produtoRepository.findByCodigo(produto.getCodigo())
        .filter(outro -> !outro.getId().equals(produto.getId()))      // ignora ele mesmo na edição
        .ifPresent(outro -> result.rejectValue("codigo", "duplicado", "Já existe um produto com este código."));
```
(repository: `Optional<Produto> findByCodigo(String codigo);`)

**No banco**: `UNIQUE`, `NOT NULL`, `CHECK` — a última linha de defesa.

---

## 12. EXEMPLO COMPLETO: Livro → Produto (passo a passo)

Objetivo: o tema da prova é "controle de produtos" com `nome`, `categoria`, `preco`, `estoque`.

| Livro (hoje) | Produto (depois) |
|---|---|
| `titulo` | `nome` |
| `autor` | *(removido)* |
| `isbn` (único) | `codigo` (único) |
| `categoria` | `categoria` |
| `quantidade` | `estoque` |
| `quantidadeDisponivel` | *(removido — sem empréstimo, não existe "disponível")* |
| — | `preco` (novo) |

**Passo 1 — Renomear** `Livro` → `Produto`, `LivroRepository` → `ProdutoRepository`, `LivroController` → `ProdutoController` (refactor da IDE) e pasta `templates/livros` → `templates/produtos`.

**Passo 2 — `Produto.java`** (resultado final):
```java
@Entity
@Table(name = "produtos")
public class Produto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome.")
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String nome;

    @NotBlank(message = "Informe o código.")
    @Size(max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @NotBlank(message = "Informe a categoria.")
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String categoria;

    @NotNull(message = "Informe o preço.")
    @DecimalMin(value = "0.0", message = "O preço não pode ser negativo.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @NotNull(message = "Informe o estoque.")
    @Min(value = 0, message = "O estoque não pode ser negativo.")
    @Column(nullable = false)
    private Integer estoque;
    // getters e setters de todos os campos
}
```

**Passo 3 — `ProdutoRepository`** (busca por nome, código ou categoria):
```java
public interface ProdutoRepository extends JpaRepository<Produto, Long> {
    Optional<Produto> findByCodigo(String codigo);

    @Query("select p from Produto p "
         + "where lower(p.nome) like lower(concat('%', :q, '%')) "
         + "   or lower(p.codigo) like lower(concat('%', :q, '%')) "
         + "   or lower(p.categoria) like lower(concat('%', :q, '%'))")
    List<Produto> buscar(@Param("q") String q, Sort sort);
}
```
(apague o método `buscarParaAtualizar` com `@Lock` e `findByQuantidadeDisponivel...` — não são mais necessários.)

**Passo 4 — `ProdutoController.salvar`** fica **mais simples** (sem a conta de exemplares emprestados):
```java
@PostMapping("/salvar")
public String salvar(@Valid @ModelAttribute("produto") Produto produto, BindingResult result, RedirectAttributes ra) {
    if (produto.getCodigo() != null) {
        produtoRepository.findByCodigo(produto.getCodigo())
                .filter(outro -> !outro.getId().equals(produto.getId()))
                .ifPresent(outro -> result.rejectValue("codigo", "duplicado", "Já existe um produto com este código."));
    }
    if (result.hasErrors()) return "produtos/formulario";

    boolean novo = produto.getId() == null;
    produtoRepository.save(produto);
    ra.addFlashAttribute("sucesso", novo ? "Produto cadastrado com sucesso." : "Produto atualizado com sucesso.");
    return "redirect:/produtos";
}
```
`CAMPOS_ORDENAVEIS = Set.of("id", "nome", "codigo", "categoria", "preco", "estoque")` e a ordenação padrão `"nome"`.
No `excluir`: se existir `Pedido` ligado, bloqueie (seção 10); caso contrário `produtoRepository.delete(...)`.

**Passo 5 — `schema.sql`**: substitua a tabela `livros` pela tabela `produtos` da seção 9 (com `codigo VARCHAR(20) NOT NULL` + `UNIQUE` e `categoria`). Ajuste a tabela `emprestimos` → `pedidos` (seção 10) e o `data.sql`.

**Passo 6 — `listar.html`**: cabeçalhos
```html
<th th:replace="~{fragments/layout :: ordenavel('Nome','nome','/produtos')}"></th>
<th th:replace="~{fragments/layout :: ordenavel('Código','codigo','/produtos')}"></th>
<th th:replace="~{fragments/layout :: ordenavel('Categoria','categoria','/produtos')}"></th>
<th th:replace="~{fragments/layout :: ordenavel('Preço','preco','/produtos')}"></th>
<th th:replace="~{fragments/layout :: ordenavel('Estoque','estoque','/produtos')}"></th>
```
células: `<td th:text="${p.nome}">`, `...${p.codigo}`, `...${p.categoria}`, preço formatado `<td th:text="${#numbers.formatDecimal(p.preco, 1, 'POINT', 2, 'COMMA')}">`, `...${p.estoque}`.

**Passo 7 — `formulario.html`**: campos `nome`, `codigo`, `categoria`, `preco` (`type="number" step="0.01"`), `estoque`. Remova `autor`, `isbn` e o texto "quantidade disponível".

**Passo 8 — Menu e dashboard**: `Livros` → `Produtos` (seção 7); no `HomeController` use `produtoRepository.count()`.

**Passo 9 — Testes do dia**: `DROP DATABASE`, subir, login, cadastrar produto com código repetido (erro), editar, buscar, ordenar por preço, excluir.

Se **excluir** o módulo de Empréstimos por não precisar dele: apague `EmprestimoController`, `EmprestimoService`, `EmprestimoRepository`, `EmprestimoForm`, `templates/emprestimos/`, o link do menu, o bloco da dashboard e a tabela `emprestimos` — **e também** as chamadas ao `EmprestimoRepository` em `AlunoController`, `LivroController` e `HomeController` (o projeto não compila enquanto sobrar referência).

---

## 13. Erros comuns — como reconhecer e resolver

| Mensagem / sintoma | Causa | Correção |
|---|---|---|
| `Table 'saep_biblioteca.xxx' doesn't exist` | `@Table(name)` diferente da tabela, ou `schema.sql` não criou | Confira o nome em `@Table` e no `CREATE TABLE`; `DROP DATABASE` e suba de novo |
| `Unknown column 'x' in 'field list'` | Campo novo na entity sem coluna no banco, ou nome em camelCase na SQL | Crie a coluna em snake_case; `DROP DATABASE` (seção 9) |
| `Field 'x' doesn't have a default value` | Coluna `NOT NULL` no banco e campo não preenchido | Preencha o campo ou deixe a coluna `NULL` |
| `Duplicate entry '...' for key` | Violou `UNIQUE` | Valide duplicidade no controller (seção 11) |
| `Cannot delete or update a parent row: a foreign key constraint fails` | Excluir registro usado por outra tabela | Bloqueie/desative no controller (seção 10) |
| `Neither BindingResult nor plain target object for bean name 'produto'` | Voltou ao formulário sem `model.addAttribute("produto", ...)` ou `th:object` com nome diferente | Use `@ModelAttribute("produto")` no `salvar` e o mesmo nome no `th:object` |
| `Property or field 'x' cannot be found on object` | Falta getter (ou nome errado) | Gere o getter; confira a ortografia |
| `Error resolving template [...]` / página 404 | String retornada ≠ caminho do arquivo | `return "produtos/listar"` ↔ `templates/produtos/listar.html` |
| `403 Forbidden` ao enviar formulário | Sem token CSRF | Use `th:action="@{...}"` (não `action="..."`) |
| `405 Method Not Allowed` | Formulário `POST` para rota `@GetMapping` (ou o contrário) | Alinhe `method` do `<form>` com a anotação |
| Edição cria registro novo | Faltou `<input type="hidden" th:field="*{id}">` | Adicione no formulário |
| Campo numérico/data: `Failed to convert ... typeMismatch` | Texto inválido; data sem `@DateTimeFormat` | `@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)` no `LocalDate` |
| `LazyInitializationException` | Acesso a relação LAZY fora da sessão | `join fetch` na consulta (seção 10) |
| `Access denied for user` | Credenciais do MySQL | `DB_USER` / `DB_PASSWORD` |
| `Port 8080 was already in use` | Outra aplicação rodando | Pare a anterior ou mude `server.port` |
| Login sempre volta com "inválidos" | Usuário não existe/hash errado no banco | `DROP DATABASE` para recarregar o `data.sql`; confira `admin / admin123` |
| Mudou HTML e nada muda | Cache do navegador | `Ctrl+F5` (o cache do Thymeleaf já está desligado) |
| `package jakarta.xxx does not exist` | Dependência faltando ou Java < 17 | Confira o `pom.xml` e o JDK 21; "Reload Maven" na IDE |

---

## 14. Estratégia de tempo na prova

1. **Leia o enunciado inteiro** e liste as entidades, os campos e as regras (2 min).
2. Copie/renomeie a entidade principal e a tabela → **suba o sistema com 1 CRUD funcionando** (15–20 min).
3. Entidades seguintes (copie e cole), depois relacionamentos/FK.
4. Regras de negócio (estoque, datas, status) — no `Service`, com `@Transactional`.
5. Busca, ordenação, validações, mensagens.
6. Por último: dashboard e visual. **Funcionamento > estética.**
7. Faça commit/backup a cada etapa que funciona.
