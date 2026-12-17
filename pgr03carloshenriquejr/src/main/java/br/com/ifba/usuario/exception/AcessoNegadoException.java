package br.com.ifba.usuario.exception;

// lancada quando alguem sem permissao tenta uma acao restrita ao ADMIN
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException() {
        super("Você não tem permissão para esta ação.");
    }
}