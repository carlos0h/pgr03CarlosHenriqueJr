package br.com.ifba.usuario.service;

import br.com.ifba.usuario.dao.FakeUsuarioDao;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.enums.Perfil;
import br.com.ifba.usuario.exception.AcessoNegadoException;
import br.com.ifba.usuario.exception.DadosInvalidosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioServicePerfilTest {

    private FakeUsuarioDao dao;
    private UsuarioService service;
    private Usuario chefe;
    private Usuario ana;

    @BeforeEach
    void preparar() {
        dao = new FakeUsuarioDao();
        service = new UsuarioService(dao);
        chefe = novo("Chefe", "11111111111", "chefe", Perfil.ADMIN);
        ana = novo("Ana", "98765432100", "ana", Perfil.USUARIO);
        dao.save(chefe);
        dao.save(ana);
    }

    private Usuario novo(String nome, String cpf, String login, Perfil perfil) {
        Usuario usuario = new Usuario(nome, cpf, login, "654321");
        usuario.setEmail(login + "@email.com");
        usuario.setPerfil(perfil);
        return usuario;
    }

    @Test
    void adminPromoveUmUsuario() {
        service.alterarPerfil(chefe, ana, Perfil.ADMIN);

        assertEquals(Perfil.ADMIN, dao.findById(ana.getId()).getPerfil());
    }

    @Test
    void usuarioComumNaoAlteraPerfil() {
        assertThrows(AcessoNegadoException.class, () -> service.alterarPerfil(ana, ana, Perfil.ADMIN));

        assertEquals(Perfil.USUARIO, ana.getPerfil());
    }

    @Test
    void oUltimoAdminNaoPodeSerRebaixado() {
        assertThrows(DadosInvalidosException.class, () -> service.alterarPerfil(chefe, chefe, Perfil.USUARIO));

        assertEquals(Perfil.ADMIN, chefe.getPerfil());
    }

    @Test
    void oUltimoAdminNaoPodeSerExcluido() {
        assertThrows(DadosInvalidosException.class, () -> service.excluir(chefe));

        assertTrue(dao.existsById(chefe.getId()));
    }

    @Test
    void comDoisAdminsUmDelesPodeSerExcluido() {
        service.alterarPerfil(chefe, ana, Perfil.ADMIN);

        service.excluir(ana);

        assertFalse(dao.existsById(ana.getId()));
    }

    @Test
    void cadastroPelaTelaIgnoraOPerfilAdmin() {
        Usuario esperto = novo("Zeca", "22222222222", "zeca", Perfil.ADMIN);

        service.cadastrar(esperto);

        assertEquals(Perfil.USUARIO, esperto.getPerfil());
    }
}