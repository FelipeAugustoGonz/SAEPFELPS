package com.saep.starter.service;

import com.saep.starter.dto.EmprestimoForm;
import com.saep.starter.entity.Aluno;
import com.saep.starter.entity.Emprestimo;
import com.saep.starter.entity.Livro;
import com.saep.starter.exception.RegraNegocioException;
import com.saep.starter.repository.AlunoRepository;
import com.saep.starter.repository.EmprestimoRepository;
import com.saep.starter.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Regras de negócio dos empréstimos.
 * Cada método é @Transactional: se lançar RegraNegocioException, NADA é gravado
 * (nem o empréstimo, nem a alteração da quantidade disponível).
 */
@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final AlunoRepository alunoRepository;
    private final LivroRepository livroRepository;

    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             AlunoRepository alunoRepository,
                             LivroRepository livroRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.alunoRepository = alunoRepository;
        this.livroRepository = livroRepository;
    }

    /** Registra o empréstimo e diminui a quantidade disponível do livro. */
    @Transactional
    public Emprestimo registrar(EmprestimoForm form) {
        Aluno aluno = alunoRepository.findById(form.getAlunoId())
                .orElseThrow(() -> new RegraNegocioException("Aluno não encontrado."));
        if (!aluno.isAtivo()) {
            throw new RegraNegocioException("O aluno " + aluno.getNome() + " está inativo e não pode pegar livros.");
        }

        Livro livro = livroRepository.buscarParaAtualizar(form.getLivroId())
                .orElseThrow(() -> new RegraNegocioException("Livro não encontrado."));

        validarDatas(form.getDataEmprestimo(), form.getDataDevolucaoPrevista());

        if (emprestimoRepository.existsByAlunoIdAndLivroIdAndStatus(aluno.getId(), livro.getId(), Emprestimo.ATIVO)) {
            throw new RegraNegocioException("Este aluno já está com um exemplar deste livro.");
        }
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new RegraNegocioException("Não há exemplares disponíveis de \"" + livro.getTitulo() + "\".");
        }

        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setAluno(aluno);
        emprestimo.setLivro(livro);
        emprestimo.setDataEmprestimo(form.getDataEmprestimo());
        emprestimo.setDataDevolucaoPrevista(form.getDataDevolucaoPrevista());
        emprestimo.setStatus(Emprestimo.ATIVO);
        return emprestimoRepository.save(emprestimo);
    }

    /** Devolução efetiva: marca como DEVOLVIDO e aumenta a quantidade disponível. */
    @Transactional
    public void devolver(Long id) {
        Emprestimo emprestimo = buscar(id);
        if (!Emprestimo.ATIVO.equals(emprestimo.getStatus())) {
            throw new RegraNegocioException("Este empréstimo já foi devolvido.");
        }

        Livro livro = livroRepository.buscarParaAtualizar(emprestimo.getLivro().getId())
                .orElseThrow(() -> new RegraNegocioException("Livro não encontrado."));
        livro.setQuantidadeDisponivel(Math.min(livro.getQuantidade(), livro.getQuantidadeDisponivel() + 1));

        emprestimo.setDataDevolucaoReal(LocalDate.now());
        emprestimo.setStatus(Emprestimo.DEVOLVIDO);
    }

    /** Altera SÓ a data prevista (não é devolução). Só vale para empréstimo ativo. */
    @Transactional
    public void atualizarPrevisao(Long id, LocalDate novaData) {
        Emprestimo emprestimo = buscar(id);
        if (!Emprestimo.ATIVO.equals(emprestimo.getStatus())) {
            throw new RegraNegocioException("Só é possível alterar a previsão de empréstimos ativos.");
        }
        validarDatas(emprestimo.getDataEmprestimo(), novaData);
        emprestimo.setDataDevolucaoPrevista(novaData);
    }

    /** Exclui o registro. Se ainda estava ativo, devolve o exemplar ao estoque. */
    @Transactional
    public void excluir(Long id) {
        Emprestimo emprestimo = buscar(id);
        if (Emprestimo.ATIVO.equals(emprestimo.getStatus())) {
            Livro livro = livroRepository.buscarParaAtualizar(emprestimo.getLivro().getId())
                    .orElseThrow(() -> new RegraNegocioException("Livro não encontrado."));
            livro.setQuantidadeDisponivel(Math.min(livro.getQuantidade(), livro.getQuantidadeDisponivel() + 1));
        }
        emprestimoRepository.delete(emprestimo);
    }

    @Transactional(readOnly = true)
    public Emprestimo buscar(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Empréstimo não encontrado."));
    }

    private void validarDatas(LocalDate emprestimo, LocalDate previsao) {
        if (emprestimo == null || previsao == null) {
            throw new RegraNegocioException("Informe as datas do empréstimo e da devolução prevista.");
        }
        if (previsao.isBefore(emprestimo)) {
            throw new RegraNegocioException("A data de devolução prevista não pode ser anterior à data do empréstimo.");
        }
    }
}
