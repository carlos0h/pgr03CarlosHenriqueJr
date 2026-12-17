package br.com.ifba.usuario.controller;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.enums.Perfil;
import java.io.File;
import java.util.List;
import java.util.Set;

// o que as telas podem pedir; e a unica coisa que a view conhece
public interface UsuarioIController {

    void cadastrar(String nome, String cpf, String email, String login, String senha);

    Usuario atualizar(Usuario original, String nome, String email, String login);

    Usuario alterarSenha(String login, String senhaAtual, String novaSenha);

    Usuario autenticar(String login, String senha);

    void alterarPerfil(Usuario ator, Usuario alvo, Perfil novoPerfil);

    void excluir(Usuario usuario);

    List<Usuario> listar();

    List<Usuario> buscarPorNome(String texto);

    void anexarCurriculo(Usuario usuario, File arquivo);

    CurriculoAnexo visualizarCurriculo(Usuario ator, Long usuarioId);

    Set<Long> usuariosComCurriculo();
}
