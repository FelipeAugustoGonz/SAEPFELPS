package com.saep.starter.repository;

import com.saep.starter.entity.Aluno;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    Optional<Aluno> findByMatriculaIgnoreCase(String matricula);

    Optional<Aluno> findByEmailIgnoreCase(String email);

    /** Alunos que podem pegar livros (combo do formulário de empréstimo). */
    List<Aluno> findByAtivoTrueOrderByNomeAsc();

    /** Busca por nome, matrícula ou e-mail (contém, sem diferenciar maiúsculas). */
    @Query("select a from Aluno a "
            + "where lower(a.nome) like lower(concat('%', :q, '%')) "
            + "   or lower(a.matricula) like lower(concat('%', :q, '%')) "
            + "   or lower(a.email) like lower(concat('%', :q, '%'))")
    List<Aluno> buscar(@Param("q") String q, Sort sort);
}
