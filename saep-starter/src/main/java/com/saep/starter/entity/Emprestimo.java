package com.saep.starter.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "emprestimos")
public class Emprestimo {

    public static final String ATIVO = "ATIVO";
    public static final String DEVOLVIDO = "DEVOLVIDO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // N empréstimos -> 1 aluno  (coluna aluno_id)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    // N empréstimos -> 1 livro  (coluna livro_id)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @Column(name = "data_emprestimo", nullable = false)
    private LocalDate dataEmprestimo;

    @Column(name = "data_devolucao_prevista", nullable = false)
    private LocalDate dataDevolucaoPrevista;

    @Column(name = "data_devolucao_real")
    private LocalDate dataDevolucaoReal;

    @Column(nullable = false, length = 20)
    private String status = ATIVO;

    /** Ativo e com prazo vencido. */
    public boolean isAtrasado() {
        return ATIVO.equals(status)
                && dataDevolucaoPrevista != null
                && dataDevolucaoPrevista.isBefore(LocalDate.now());
    }

    /** Texto exibido na tela: ATRASADO, ATIVO ou DEVOLVIDO. */
    public String getStatusExibicao() {
        return isAtrasado() ? "ATRASADO" : status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public Livro getLivro() { return livro; }
    public void setLivro(Livro livro) { this.livro = livro; }
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public void setDataEmprestimo(LocalDate dataEmprestimo) { this.dataEmprestimo = dataEmprestimo; }
    public LocalDate getDataDevolucaoPrevista() { return dataDevolucaoPrevista; }
    public void setDataDevolucaoPrevista(LocalDate d) { this.dataDevolucaoPrevista = d; }
    public LocalDate getDataDevolucaoReal() { return dataDevolucaoReal; }
    public void setDataDevolucaoReal(LocalDate d) { this.dataDevolucaoReal = d; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
