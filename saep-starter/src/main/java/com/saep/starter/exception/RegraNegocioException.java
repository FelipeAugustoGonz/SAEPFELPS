package com.saep.starter.exception;

/** Lançada quando uma regra de negócio é violada. A mensagem é exibida ao usuário. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
