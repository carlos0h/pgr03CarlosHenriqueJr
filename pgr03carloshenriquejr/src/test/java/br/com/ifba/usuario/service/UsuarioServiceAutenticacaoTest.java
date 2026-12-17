package br.com.ifba.usuario.service;

import br.com.ifba.usuario.dao.FakeUsuarioDao;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.enums.Perfil;
import br.com.ifba.usuario.exception.CredenciaisInvalidasException;
import br.com.ifba.usuario.exception.DadosInvalidosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioServiceAutenticacaoTest {

    private FakeUsuarioDao dao;
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        dao = new FakeUsuarioDao();
        service = new UsuarioService(dao);
        Usuario ana = new Usuario("Ana", "98765432100", "ana", "654321");
        ana.setEmail("ana@email.com");
        service.cadastrar(ana);
    }

    @Test
    void credenciaisCertasDevolvemOUsuario() {
        Usuario logado = service.autenticar("ana", "654321");

        assertEquals("Ana", logado.getNome());
    }

    @Test
    void senhaErradaLancaCredenciaisInvalidas() {
        assertThrows(CredenciaisInvalidasException.class, () -> service.autenticar("ana", "errada"));
    }

    @Test
    void loginInexistenteDaOMesmoErroDaSenhaErrada() {
        CredenciaisInvalidasException semUsuario = assertThrows(CredenciaisInvalidasException.class,
                () -> service.autenticar("ninguem", "654321"));
        CredenciaisInvalidasException senhaErrada = assertThrows(CredenciaisInvalidasException.class,
                () -> service.autenticar("ana", "errada"));

        assertEquals(semUsuario.getMessage(), senhaErrada.getMessage());
    }

    @Test
    void camposEmBrancoLancamDadosInvalidos() {
        assertThrows(DadosInvalidosException.class, () -> service.autenticar("", "654321"));
        assertThrows(DadosInvalidosException.class, () -> service.autenticar("ana", ""));
    }

    @Test
    void quemSeCadastraPelaTelaNuncaNasceAdmin() {
        assertEquals(Perfil.USUARIO, service.autenticar("ana", "654321").getPerfil());
    }
}