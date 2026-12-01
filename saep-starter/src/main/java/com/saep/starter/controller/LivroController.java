package com.saep.starter.controller;

import com.saep.starter.entity.Emprestimo;
import com.saep.starter.entity.Livro;
import com.saep.starter.repository.EmprestimoRepository;
import com.saep.starter.repository.LivroRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Controller
@RequestMapping("/livros")
public class LivroController {

    private static final Set<String> CAMPOS_ORDENAVEIS =
            Set.of("id", "titulo", "autor", "isbn", "categoria", "quantidade", "quantidadeDisponivel");

    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroController(LivroRepository livroRepository, EmprestimoRepository emprestimoRepository) {
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(defaultValue = "titulo") String ordem,
                         @RequestParam(defaultValue = "asc") String dir,
                         Model model) {
        if (!CAMPOS_ORDENAVEIS.contains(ordem)) {
            ordem = "titulo";
        }
        dir = "desc".equalsIgnoreCase(dir) ? "desc" : "asc";
        Sort sort = Sort.by("desc".equals(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, ordem);

        List<Livro> livros = (q == null || q.isBlank())
                ? livroRepository.findAll(sort)
                : livroRepository.buscar(q.trim(), sort);

        model.addAttribute("livros", livros);
        model.addAttribute("q", q);
        model.addAttribute("ordem", ordem);
        model.addAttribute("dir", dir);
        model.addAttribute("proximaDir", "asc".equals(dir) ? "desc" : "asc");
        return "livros/listar";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("livro", new Livro());
        return "livros/formulario";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Livro> livro = livroRepository.findById(id);
        if (livro.isEmpty()) {
            ra.addFlashAttribute("erro", "Livro não encontrado.");
            return "redirect:/livros";
        }
        model.addAttribute("livro", livro.get());
        return "livros/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("livro") Livro livro,
                         BindingResult result,
                         RedirectAttributes ra) {

        if (livro.getIsbn() != null) {
            livroRepository.findByIsbn(livro.getIsbn())
                    .filter(outro -> !outro.getId().equals(livro.getId()))
                    .ifPresent(outro -> result.rejectValue("isbn", "duplicado", "Já existe um livro com este ISBN."));
        }

        // Exemplares atualmente emprestados (0 se for livro novo)
        long emprestados = 0;
        if (livro.getId() != null) {
            emprestados = emprestimoRepository.countByLivroIdAndStatus(livro.getId(), Emprestimo.ATIVO);
        }
        if (livro.getQuantidade() != null && livro.getQuantidade() < emprestados) {
            result.rejectValue("quantidade", "menorQueEmprestados",
                    "A quantidade não pode ser menor que os exemplares emprestados (" + emprestados + ").");
        }
        if (result.hasErrors()) {
            return "livros/formulario";
        }

        // Disponível = total - emprestados  (sempre coerente, nunca negativo, nunca maior que o total)
        livro.setQuantidadeDisponivel(livro.getQuantidade() - (int) emprestados);

        boolean novo = livro.getId() == null;
        livroRepository.save(livro);
        ra.addFlashAttribute("sucesso", novo ? "Livro cadastrado com sucesso." : "Livro atualizado com sucesso.");
        return "redirect:/livros";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        Optional<Livro> livro = livroRepository.findById(id);
        if (livro.isEmpty()) {
            ra.addFlashAttribute("erro", "Livro não encontrado.");
        } else if (emprestimoRepository.existsByLivroIdAndStatus(id, Emprestimo.ATIVO)) {
            ra.addFlashAttribute("erro", "Não é possível excluir: existem empréstimos ativos deste livro.");
        } else if (emprestimoRepository.existsByLivroId(id)) {
            ra.addFlashAttribute("erro",
                    "Não é possível excluir: o livro possui histórico de empréstimos. "
                            + "Para retirá-lo de circulação, edite e coloque a quantidade em 0.");
        } else {
            livroRepository.delete(livro.get());
            ra.addFlashAttribute("sucesso", "Livro excluído com sucesso.");
        }
        return "redirect:/livros";
    }
}
