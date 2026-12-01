package com.saep.starter.repository;

import com.saep.starter.entity.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // ---- listagens (JOIN FETCH traz aluno e livro na mesma consulta), ordenadas pela devolução prevista ----
    @Query("select e from Emprestimo e join fetch e.aluno join fetch e.livro "
            + "order by e.dataDevolucaoPrevista asc, e.id asc")
    List<Emprestimo> listarTodos();

    @Query("select e from Emprestimo e join fetch e.aluno join fetch e.livro "
            + "where e.status = :status order by e.dataDevolucaoPrevista asc, e.id asc")
    List<Emprestimo> listarPorStatus(@Param("status") String status);

    @Query("select e from Emprestimo e join fetch e.aluno join fetch e.livro "
            + "where e.status = 'ATIVO' and e.dataDevolucaoPrevista < :hoje "
            + "order by e.dataDevolucaoPrevista asc, e.id asc")
    List<Emprestimo> listarAtrasados(@Param("hoje") LocalDate hoje);

    // ---- contagens e verificações (consultas derivadas do nome do método) ----
    long countByStatus(String status);

    long countByStatusAndDataDevolucaoPrevistaBefore(String status, LocalDate data);

    long countByLivroIdAndStatus(Long livroId, String status);

    boolean existsByAlunoId(Long alunoId);

    boolean existsByAlunoIdAndStatus(Long alunoId, String status);

    boolean existsByLivroId(Long livroId);

    boolean existsByLivroIdAndStatus(Long livroId, String status);

    boolean existsByAlunoIdAndLivroIdAndStatus(Long alunoId, Long livroId, String status);
}
