package br.com.ifba.usuario.service;

import br.com.ifba.usuario.entity.Usuario;
import java.util.List;
import br.com.ifba.usuario.enums.Perfil;

// contrato das regras de negocio de usuario
public interface UsuarioIService {

    void cadastrar(Usuario usuario);

    Usuario atualizar(Usuario usuario);

    void excluir(Usuario usuario);

    List<Usuario> listar();

    List<Usuario> buscarPorNome(String texto);

    Usuario autenticar(String login, String senha);
    
    Usuario alterarSenha(String login, String senhaAtual, String novaSenha);
    
    Usuario alterarPerfil(Usuario ator, Usuario alvo, Perfil novoPerfil);
}