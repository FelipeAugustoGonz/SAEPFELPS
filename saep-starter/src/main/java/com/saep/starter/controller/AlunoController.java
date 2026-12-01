package com.saep.starter.controller;

import com.saep.starter.entity.Aluno;
import com.saep.starter.entity.Emprestimo;
import com.saep.starter.repository.AlunoRepository;
import com.saep.starter.repository.EmprestimoRepository;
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
@RequestMapping("/alunos")
public class AlunoController {

    /** Colunas permitidas na ordenação (evita ordenar por campo inexistente). */
    private static final Set<String> CAMPOS_ORDENAVEIS = Set.of("id", "nome", "matricula", "email", "ativo");

    private final AlunoRepository alunoRepository;
    private final EmprestimoRepository emprestimoRepository;

    public AlunoController(AlunoRepository alunoRepository, EmprestimoRepository emprestimoRepository) {
        this.alunoRepository = alunoRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    // LISTAR + BUSCAR + ORDENAR:  GET /alunos?q=ana&ordem=nome&dir=asc
    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(defaultValue = "nome") String ordem,
                         @RequestParam(defaultValue = "asc") String dir,
                         Model model) {
        if (!CAMPOS_ORDENAVEIS.contains(ordem)) {
            ordem = "nome";
        }
        dir = "desc".equalsIgnoreCase(dir) ? "desc" : "asc";
        Sort sort = Sort.by("desc".equals(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, ordem);

        List<Aluno> alunos = (q == null || q.isBlank())
                ? alunoRepository.findAll(sort)
                : alunoRepository.buscar(q.trim(), sort);

        model.addAttribute("alunos", alunos);
        model.addAttribute("q", q);
        model.addAttribute("ordem", ordem);
        model.addAttribute("dir", dir);
        model.addAttribute("proximaDir", "asc".equals(dir) ? "desc" : "asc");
        return "alunos/listar";
    }

    // CADASTRAR (abre o formulário vazio)
    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("aluno", new Aluno());
        return "alunos/formulario";
    }

    // EDITAR (abre o formulário preenchido)
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Aluno> aluno = alunoRepository.findById(id);
        if (aluno.isEmpty()) {
            ra.addFlashAttribute("erro", "Aluno não encontrado.");
            return "redirect:/alunos";
        }
        model.addAttribute("aluno", aluno.get());
        return "alunos/formulario";
    }

    // SALVAR (serve para cadastro e edição: se vier id, atualiza; se não, insere)
    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("aluno") Aluno aluno,
                         BindingResult result,
                         RedirectAttributes ra) {

        if (aluno.getMatricula() != null) {
            alunoRepository.findByMatriculaIgnoreCase(aluno.getMatricula())
                    .filter(outro -> !outro.getId().equals(aluno.getId()))
                    .ifPresent(outro -> result.rejectValue("matricula", "duplicada",
                            "Já existe um aluno com esta matrícula."));
        }
        if (aluno.getEmail() != null) {
            alunoRepository.findByEmailIgnoreCase(aluno.getEmail())
                    .filter(outro -> !outro.getId().equals(aluno.getId()))
                    .ifPresent(outro -> result.rejectValue("email", "duplicado",
                            "Já existe um aluno com este e-mail."));
        }
        if (result.hasErrors()) {
            return "alunos/formulario";   // volta para o formulário mostrando os erros
        }

        boolean novo = aluno.getId() == null;
        alunoRepository.save(aluno);
        ra.addFlashAttribute("sucesso", novo ? "Aluno cadastrado com sucesso." : "Aluno atualizado com sucesso.");
        return "redirect:/alunos";
    }

    // EXCLUIR (com proteção de integridade)
    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        Optional<Aluno> opt = alunoRepository.findById(id);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("erro", "Aluno não encontrado.");
            return "redirect:/alunos";
        }
        Aluno aluno = opt.get();

        if (emprestimoRepository.existsByAlunoIdAndStatus(id, Emprestimo.ATIVO)) {
            ra.addFlashAttribute("erro", "Não é possível excluir: o aluno possui empréstimos ativos.");
        } else if (emprestimoRepository.existsByAlunoId(id)) {
            // Tem histórico: não pode apagar (FK). Desativa para preservar o histórico.
            aluno.setAtivo(false);
            alunoRepository.save(aluno);
            ra.addFlashAttribute("sucesso",
                    "O aluno possui histórico de empréstimos, por isso foi desativado em vez de excluído.");
        } else {
            alunoRepository.delete(aluno);
            ra.addFlashAttribute("sucesso", "Aluno excluído com sucesso.");
        }
        return "redirect:/alunos";
    }
}
