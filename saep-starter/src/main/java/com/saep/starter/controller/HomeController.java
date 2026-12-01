package com.saep.starter.controller;

import com.saep.starter.entity.Emprestimo;
import com.saep.starter.repository.AlunoRepository;
import com.saep.starter.repository.EmprestimoRepository;
import com.saep.starter.repository.LivroRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
public class HomeController {

    private final AlunoRepository alunoRepository;
    private final LivroRepository livroRepository;
    private final EmprestimoRepository emprestimoRepository;

    public HomeController(AlunoRepository alunoRepository,
                          LivroRepository livroRepository,
                          EmprestimoRepository emprestimoRepository) {
        this.alunoRepository = alunoRepository;
        this.livroRepository = livroRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @GetMapping("/")
    public String raiz() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalAlunos", alunoRepository.count());
        model.addAttribute("totalLivros", livroRepository.count());
        model.addAttribute("emprestimosAtivos", emprestimoRepository.countByStatus(Emprestimo.ATIVO));
        model.addAttribute("emprestimosAtrasados",
                emprestimoRepository.countByStatusAndDataDevolucaoPrevistaBefore(Emprestimo.ATIVO, LocalDate.now()));
        return "dashboard";
    }
}
