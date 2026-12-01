package com.saep.starter.repository;

import com.saep.starter.entity.Livro;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    Optional<Livro> findByIsbn(String isbn);

    /** Livros com exemplar livre (combo do formulário de empréstimo). */
    List<Livro> findByQuantidadeDisponivelGreaterThanOrderByTituloAsc(int minimo);

    /** Busca por título, autor ou ISBN. */
    @Query("select l from Livro l "
            + "where lower(l.titulo) like lower(concat('%', :q, '%')) "
            + "   or lower(l.autor) like lower(concat('%', :q, '%')) "
            + "   or lower(l.isbn) like lower(concat('%', :q, '%'))")
    List<Livro> buscar(@Param("q") String q, Sort sort);

    /** Trava a linha do livro durante a transação (evita dois empréstimos simultâneos do último exemplar). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Livro l where l.id = :id")
    Optional<Livro> buscarParaAtualizar(@Param("id") Long id);
}
