package br.com.ifba.usuario.service;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.enums.Perfil;
import br.com.ifba.usuario.exception.AcessoNegadoException;
import br.com.ifba.usuario.exception.DadosInvalidosException;
import br.com.ifba.usuario.repositorio.FakeCurriculoAnexoRepository;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CurriculoServiceTest {

    private FakeCurriculoAnexoRepository repository;
    private CurriculoService service;
    private Usuario ana;
    private Usuario bia;
    private Usuario chefe;

    @BeforeEach
    void preparar() {
        repository = new FakeCurriculoAnexoRepository();
        service = new CurriculoService(repository);
        ana = usuario(1L, "ana", Perfil.USUARIO);
        bia = usuario(2L, "bia", Perfil.USUARIO);
        chefe = usuario(3L, "chefe", Perfil.ADMIN);
    }

    private Usuario usuario(Long id, String login, Perfil perfil) {
        Usuario u = new Usuario("Nome " + login, "0000000000" + id, login, "654321");
        u.setId(id);
        u.setPerfil(perfil);
        return u;
    }

    // bytes que comecam com %PDF, como um PDF de verdade
    private byte[] pdf(int tamanho) {
        byte[] bytes = new byte[tamanho];
        byte[] cabecalho = "%PDF-1.4".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(cabecalho, 0, bytes, 0, Math.min(cabecalho.length, tamanho));
        return bytes;
    }

    @Test
    void anexarPdfValidoGuardaOCurriculo() {
        CurriculoAnexo salvo = service.anexar(ana, "cv.pdf", pdf(1000));

        assertEquals(1L, salvo.getUsuarioId());
        assertEquals("cv.pdf", salvo.getNomeArquivo());
        assertEquals(1000, salvo.getTamanho());
    }

    @Test
    void arquivoQueNaoTermina_emPdfERecusado() {
        assertThrows(DadosInvalidosException.class, () -> service.anexar(ana, "cv.docx", pdf(1000)));
    }

    @Test
    void arquivoComNomePdfMasConteudoDeOutraCoisaERecusado() {
        byte[] texto = "isto nao e um pdf".getBytes(StandardCharsets.US_ASCII);

        assertThrows(DadosInvalidosException.class, () -> service.anexar(ana, "cv.pdf", texto));
    }

    @Test
    void arquivoVazioERecusado() {
        assertThrows(DadosInvalidosException.class, () -> service.anexar(ana, "cv.pdf", new byte[0]));
    }

    @Test
    void arquivoMaiorQueOLimiteERecusado() {
        byte[] grande = pdf((int) CurriculoIService.TAMANHO_MAXIMO_BYTES + 1);

        assertThrows(DadosInvalidosException.class, () -> service.anexar(ana, "cv.pdf", grande));
    }

    @Test
    void anexarDeNovoSubstituiOCurriculoAnterior() {
        service.anexar(ana, "antigo.pdf", pdf(100));
        service.anexar(ana, "novo.pdf", pdf(200));

        assertEquals(1, repository.total());
        assertEquals("novo.pdf", service.visualizar(ana, 1L).getNomeArquivo());
    }

    @Test
    void adminVeOCurriculoDeQualquerUsuario() {
        service.anexar(ana, "cv.pdf", pdf(100));

        assertEquals("cv.pdf", service.visualizar(chefe, 1L).getNomeArquivo());
    }

    @Test
    void usuarioVeOProprioCurriculo() {
        service.anexar(ana, "cv.pdf", pdf(100));

        assertEquals("cv.pdf", service.visualizar(ana, 1L).getNomeArquivo());
    }

    @Test
    void usuarioComumNaoVeOCurriculoDeOutro() {
        service.anexar(ana, "cv.pdf", pdf(100));

        assertThrows(AcessoNegadoException.class, () -> service.visualizar(bia, 1L));
    }

    @Test
    void verQuemNaoAnexouAvisaEmVezDeQuebrar() {
        assertThrows(DadosInvalidosException.class, () -> service.visualizar(chefe, 1L));
    }

    @Test
    void usuariosComCurriculoListaSoQuemAnexou() {
        service.anexar(ana, "cv.pdf", pdf(100));

        assertTrue(service.usuariosComCurriculo().contains(1L));
        assertFalse(service.usuariosComCurriculo().contains(2L));
    }
}
