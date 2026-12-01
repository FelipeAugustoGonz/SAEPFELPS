package com.saep.starter.controller;

import com.saep.starter.dto.EmprestimoForm;
import com.saep.starter.entity.Emprestimo;
import com.saep.starter.exception.RegraNegocioException;
import com.saep.starter.repository.AlunoRepository;
import com.saep.starter.repository.EmprestimoRepository;
import com.saep.starter.repository.LivroRepository;
import com.saep.starter.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;
    private final EmprestimoRepository emprestimoRepository;
    private final AlunoRepository alunoRepository;
    private final LivroRepository livroRepository;

    public EmprestimoController(EmprestimoService emprestimoService,
                                EmprestimoRepository emprestimoRepository,
                                AlunoRepository alunoRepository,
                                LivroRepository livroRepository) {
        this.emprestimoService = emprestimoService;
        this.emprestimoRepository = emprestimoRepository;
        this.alunoRepository = alunoRepository;
        this.livroRepository = livroRepository;
    }

    // LISTAR: filtro = todos | ativos | concluidos | atrasados  (sempre ordenado por devolução prevista)
    @GetMapping
    public String listar(@RequestParam(defaultValue = "todos") String filtro, Model model) {
        List<Emprestimo> emprestimos = switch (filtro) {
            case "ativos" -> emprestimoRepository.listarPorStatus(Emprestimo.ATIVO);
            case "concluidos" -> emprestimoRepository.listarPorStatus(Emprestimo.DEVOLVIDO);
            case "atrasados" -> emprestimoRepository.listarAtrasados(LocalDate.now());
            default -> emprestimoRepository.listarTodos();
        };
        model.addAttribute("emprestimos", emprestimos);
        model.addAttribute("filtro", filtro);
        return "emprestimos/listar";
    }

    // NOVO EMPRÉSTIMO
    @GetMapping("/novo")
    public String novo(Model model) {
        EmprestimoForm form = new EmprestimoForm();
        form.setDataEmprestimo(LocalDate.now());
        form.setDataDevolucaoPrevista(LocalDate.now().plusDays(7));
        model.addAttribute("emprestimoForm", form);
        carregarCombos(model);
        return "emprestimos/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("emprestimoForm") EmprestimoForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes ra) {
        if (!result.hasErrors()) {
            try {
                emprestimoService.registrar(form);
                ra.addFlashAttribute("sucesso", "Empréstimo registrado com sucesso.");
                return "redirect:/emprestimos";
            } catch (RegraNegocioException e) {
                model.addAttribute("erro", e.getMessage());
            }
        }
        carregarCombos(model);
        return "emprestimos/formulario";
    }

    // ALTERAR DATA DE DEVOLUÇÃO PREVISTA (não é devolução!)
    @GetMapping("/{id}/previsao")
    public String previsao(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            model.addAttribute("emprestimo", emprestimoService.buscar(id));
            return "emprestimos/previsao";
        } catch (RegraNegocioException e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/emprestimos";
        }
    }

    @PostMapping("/{id}/previsao")
    public String atualizarPrevisao(@PathVariable Long id,
                                    @RequestParam(required = false)
                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate novaData,
                                    RedirectAttributes ra) {
        try {
            if (novaData == null) {
                throw new RegraNegocioException("Informe a nova data de devolução prevista.");
            }
            emprestimoService.atualizarPrevisao(id, novaData);
            ra.addFlashAttribute("sucesso", "Data de devolução prevista atualizada.");
            return "redirect:/emprestimos";
        } catch (RegraNegocioException e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/emprestimos/" + id + "/previsao";
        }
    }

    // REGISTRAR DEVOLUÇÃO
    @PostMapping("/{id}/devolver")
    public String devolver(@PathVariable Long id, RedirectAttributes ra) {
        try {
            emprestimoService.devolver(id);
            ra.addFlashAttribute("sucesso", "Devolução registrada com sucesso.");
        } catch (RegraNegocioException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/emprestimos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            emprestimoService.excluir(id);
            ra.addFlashAttribute("sucesso", "Empréstimo excluído.");
        } catch (RegraNegocioException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/emprestimos";
    }

    private void carregarCombos(Model model) {
        model.addAttribute("alunos", alunoRepository.findByAtivoTrueOrderByNomeAsc());
        model.addAttribute("livros", livroRepository.findByQuantidadeDisponivelGreaterThanOrderByTituloAsc(0));
    }
}
