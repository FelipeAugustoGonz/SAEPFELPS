package com.saep.starter.controller;

import com.saep.starter.entity.Usuario;
import com.saep.starter.repository.UsuarioRepository;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;

/** Comportamento comum a todos os controllers. */
@ControllerAdvice
public class GlobalControllerAdvice {

    private final UsuarioRepository usuarioRepository;

    public GlobalControllerAdvice(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /** Remove espaços das pontas dos campos de texto; texto vazio vira null. */
    @InitBinder
    public void configurarBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    /** Disponibiliza ${usuarioNome} para o menu lateral de todas as páginas. */
    @ModelAttribute("usuarioNome")
    public String usuarioNome(Principal principal) {
        if (principal == null) {
            return null;
        }
        return usuarioRepository.findByUsername(principal.getName())
                .map(Usuario::getNome)
                .orElse(principal.getName());
    }
}
