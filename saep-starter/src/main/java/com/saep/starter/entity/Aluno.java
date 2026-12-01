package com.saep.starter.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "alunos")
public class Aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome.")
    @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "Informe a matrícula.")
    @Size(max = 20, message = "A matrícula pode ter no máximo 20 caracteres.")
    @Column(nullable = false, unique = true, length = 20)
    private String matricula;

    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "E-mail inválido.")
    @Size(max = 120, message = "O e-mail pode ter no máximo 120 caracteres.")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Size(max = 20, message = "O telefone pode ter no máximo 20 caracteres.")
    @Column(length = 20)
    private String telefone;

    @Column(nullable = false)
    private boolean ativo = true;

    /** Mostra só os 4 últimos dígitos na listagem (proteção simples de dados pessoais). */
    public String getTelefoneMascarado() {
        if (telefone == null || telefone.isBlank()) {
            return "-";
        }
        String digitos = telefone.replaceAll("\\D", "");
        if (digitos.length() <= 4) {
            return "****";
        }
        return "(**) *****-" + digitos.substring(digitos.length() - 4);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
