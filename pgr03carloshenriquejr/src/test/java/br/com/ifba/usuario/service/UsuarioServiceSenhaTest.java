package br.com.ifba.usuario.service;

import br.com.ifba.usuario.dao.FakeUsuarioDao;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.exception.CredenciaisInvalidasException;
import br.com.ifba.usuario.exception.DadosInvalidosException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UsuarioServiceSenhaTest {

    private UsuarioService service;

    @BeforeEach
    void preparar() {
        service = new UsuarioService(new FakeUsuarioDao());
        Usuario ana = new Usuario("Ana", "98765432100", "ana", "654321");
        ana.setEmail("ana@email.com");
        service.cadastrar(ana);
    }

    @Test
    void senhaNovaPassaAValerEASenhaVelhaNao() {
        service.alterarSenha("ana", "654321", "novaSenha1");

        assertDoesNotThrow(() -> service.autenticar("ana", "novaSenha1"));
        assertThrows(CredenciaisInvalidasException.class, () -> service.autenticar("ana", "654321"));
    }

    @Test
    void senhaAtualErradaNaoTrocaNada() {
        assertThrows(DadosInvalidosException.class, () -> service.alterarSenha("ana", "errada", "novaSenha1"));

        assertDoesNotThrow(() -> service.autenticar("ana", "654321"));
    }

    @Test
    void novaSenhaCurtaERecusada() {
        assertThrows(DadosInvalidosException.class, () -> service.alterarSenha("ana", "654321", "123"));
    }

    @Test
    void novaSenhaComPalavraProibidaERecusada() {
        assertThrows(DadosInvalidosException.class, () -> service.alterarSenha("ana", "654321", "senha123"));
    }
}