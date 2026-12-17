package br.com.ifba.usuario.exception;

// lancada quando o login nao existe ou a senha nao confere
// a mensagem e a mesma nos dois casos, para nao revelar se o login existe
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        super("Login ou senha incorretos.");
    }
}