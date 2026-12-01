package com.saep.starter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "livros")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o título.")
    @Size(max = 150, message = "O título pode ter no máximo 150 caracteres.")
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "Informe o autor.")
    @Size(max = 100, message = "O autor pode ter no máximo 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String autor;

    @NotBlank(message = "Informe o ISBN.")
    @Size(max = 20, message = "O ISBN pode ter no máximo 20 caracteres.")
    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @NotBlank(message = "Informe a categoria.")
    @Size(max = 60, message = "A categoria pode ter no máximo 60 caracteres.")
    @Column(nullable = false, length = 60)
    private String categoria;

    @NotNull(message = "Informe a quantidade.")
    @Min(value = 0, message = "A quantidade não pode ser negativa.")
    @Column(nullable = false)
    private Integer quantidade;

    /** Calculada pelo sistema: quantidade - empréstimos ativos. Não vem do formulário. */
    @Column(name = "quantidade_disponivel", nullable = false)
    private int quantidadeDisponivel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public Integer getQuantidade() { return quantidade; }
    public void setQuantidade(Integer quantidade) { this.quantidade = quantidade; }
    public int getQuantidadeDisponivel() { return quantidadeDisponivel; }
    public void setQuantidadeDisponivel(int quantidadeDisponivel) { this.quantidadeDisponivel = quantidadeDisponivel; }
}
