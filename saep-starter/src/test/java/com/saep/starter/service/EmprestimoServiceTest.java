package com.saep.starter.service;

import com.saep.starter.dto.EmprestimoForm;
import com.saep.starter.entity.Aluno;
import com.saep.starter.entity.Emprestimo;
import com.saep.starter.entity.Livro;
import com.saep.starter.exception.RegraNegocioException;
import com.saep.starter.repository.AlunoRepository;
import com.saep.starter.repository.EmprestimoRepository;
import com.saep.starter.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Testes das regras de negócio (sem banco: os repositórios são simulados com Mockito). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EmprestimoServiceTest {

    @Mock private EmprestimoRepository emprestimoRepository;
    @Mock private AlunoRepository alunoRepository;
    @Mock private LivroRepository livroRepository;

    private EmprestimoService service;
    private Aluno aluno;
    private Livro livro;

    @BeforeEach
    void preparar() {
        service = new EmprestimoService(emprestimoRepository, alunoRepository, livroRepository);

        aluno = new Aluno();
        aluno.setId(1L);
        aluno.setNome("Ana");
        aluno.setAtivo(true);

        livro = new Livro();
        livro.setId(10L);
        livro.setTitulo("Dom Casmurro");
        livro.setQuantidade(3);
        livro.setQuantidadeDisponivel(2);

        when(alunoRepository.findById(1L)).thenReturn(Optional.of(aluno));
        when(livroRepository.buscarParaAtualizar(10L)).thenReturn(Optional.of(livro));
        when(emprestimoRepository.save(any(Emprestimo.class))).thenAnswer(i -> i.getArgument(0));
    }

    private EmprestimoForm form(LocalDate emprestimo, LocalDate previsao) {
        EmprestimoForm f = new EmprestimoForm();
        f.setAlunoId(1L);
        f.setLivroId(10L);
        f.setDataEmprestimo(emprestimo);
        f.setDataDevolucaoPrevista(previsao);
        return f;
    }

    @Test
    void registrarDiminuiQuantidadeDisponivel() {
        Emprestimo e = service.registrar(form(LocalDate.now(), LocalDate.now().plusDays(7)));

        assertEquals(1, livro.getQuantidadeDisponivel());
        assertEquals(Emprestimo.ATIVO, e.getStatus());
    }

    @Test
    void naoPermiteEmprestarSemExemplarDisponivel() {
        livro.setQuantidadeDisponivel(0);

        assertThrows(RegraNegocioException.class,
                () -> service.registrar(form(LocalDate.now(), LocalDate.now().plusDays(7))));
        assertEquals(0, livro.getQuantidadeDisponivel());
    }

    @Test
    void naoPermiteDevolucaoPrevistaAnteriorAoEmprestimo() {
        assertThrows(RegraNegocioException.class,
                () -> service.registrar(form(LocalDate.now(), LocalDate.now().minusDays(1))));
    }

    @Test
    void naoPermiteAlunoInativo() {
        aluno.setAtivo(false);

        assertThrows(RegraNegocioException.class,
                () -> service.registrar(form(LocalDate.now(), LocalDate.now().plusDays(7))));
    }

    @Test
    void devolverAumentaDisponivelEMarcaDevolvido() {
        Emprestimo e = new Emprestimo();
        e.setId(5L);
        e.setAluno(aluno);
        e.setLivro(livro);
        e.setStatus(Emprestimo.ATIVO);
        when(emprestimoRepository.findById(5L)).thenReturn(Optional.of(e));

        service.devolver(5L);

        assertEquals(3, livro.getQuantidadeDisponivel());
        assertEquals(Emprestimo.DEVOLVIDO, e.getStatus());
        assertNotNull(e.getDataDevolucaoReal());
    }

    @Test
    void naoPermiteDevolucaoDuplicada() {
        Emprestimo e = new Emprestimo();
        e.setId(6L);
        e.setAluno(aluno);
        e.setLivro(livro);
        e.setStatus(Emprestimo.DEVOLVIDO);
        when(emprestimoRepository.findById(6L)).thenReturn(Optional.of(e));

        assertThrows(RegraNegocioException.class, () -> service.devolver(6L));
        assertEquals(2, livro.getQuantidadeDisponivel());
    }
}
