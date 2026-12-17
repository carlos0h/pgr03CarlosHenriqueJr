package br.com.ifba.usuario.controller;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.enums.Perfil;
import br.com.ifba.usuario.exception.DadosInvalidosException;
import br.com.ifba.usuario.service.CurriculoIService;
import br.com.ifba.usuario.service.UsuarioIService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;

// recebe os pedidos da tela, monta o objeto e repassa aos services
@Controller
@RequiredArgsConstructor
public class UsuarioController implements UsuarioIController {

    private final UsuarioIService service;
    private final CurriculoIService curriculoService;

    @Override
    public void cadastrar(String nome, String cpf, String email, String login, String senha) {
        Usuario usuario = new Usuario(nome, cpf, login, senha);
        usuario.setEmail(email);
        service.cadastrar(usuario);
    }

    @Override
    public Usuario atualizar(Usuario original, String nome, String email, String login) {
        // monta uma copia com os dados novos: o objeto que a tela mostra so muda se der certo
        Usuario atualizado = new Usuario(nome, original.getCpf(), login, original.getSenha());
        atualizado.setId(original.getId());
        atualizado.setEmail(email);
        atualizado.setPerfil(original.getPerfil()); // sem isto, editar um ADM o rebaixaria a USUARIO
        return service.atualizar(atualizado);
    }

    @Override
    public Usuario alterarSenha(String login, String senhaAtual, String novaSenha) {
        return service.alterarSenha(login, senhaAtual, novaSenha);
    }

    @Override
    public Usuario autenticar(String login, String senha) {
        return service.autenticar(login, senha);
    }

    @Override
    public void alterarPerfil(Usuario ator, Usuario alvo, Perfil novoPerfil) {
        service.alterarPerfil(ator, alvo, novoPerfil);
    }

    @Override
    public void excluir(Usuario usuario) {
        service.excluir(usuario);
    }

    @Override
    public List<Usuario> listar() {
        return service.listar();
    }

    @Override
    public List<Usuario> buscarPorNome(String texto) {
        return service.buscarPorNome(texto);
    }

    @Override
    public void anexarCurriculo(Usuario usuario, File arquivo) {
        // confere o tamanho antes de ler, para nao carregar na memoria um arquivo enorme
        if (arquivo.length() > CurriculoIService.TAMANHO_MAXIMO_BYTES) {
            throw new DadosInvalidosException("O arquivo passa de 5 MB.");
        }
        try {
            curriculoService.anexar(usuario, arquivo.getName(), Files.readAllBytes(arquivo.toPath()));
        } catch (IOException e) {
            throw new DadosInvalidosException("Não foi possível ler o arquivo.");
        }
    }

    @Override
    public CurriculoAnexo visualizarCurriculo(Usuario ator, Long usuarioId) {
        return curriculoService.visualizar(ator, usuarioId);
    }

    @Override
    public Set<Long> usuariosComCurriculo() {
        return curriculoService.usuariosComCurriculo();
    }
}
