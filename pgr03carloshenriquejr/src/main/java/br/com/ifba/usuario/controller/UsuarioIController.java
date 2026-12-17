package br.com.ifba.usuario.controller;

import br.com.ifba.usuario.entity.Usuario;
import java.util.List;

// o que as telas podem pedir; e a unica coisa que a view conhece
public interface UsuarioIController {

    void cadastrar(String nome, String cpf, String email, String login, String senha);
    
    Usuario atualizar(Usuario original, String nome, String email, String login);

    Usuario alterarSenha(String login, String senhaAtual, String novaSenha);
    
    void excluir(Usuario usuario);

    List<Usuario> listar();

    List<Usuario> buscarPorNome(String texto);

    Usuario autenticar(String login, String senha);
}

