package br.com.ifba.usuario.service;

import br.com.ifba.infrastructure.exception.FalhaPersistenciaException;
import br.com.ifba.usuario.entity.CurriculoAnexo;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.enums.Perfil;
import br.com.ifba.usuario.exception.AcessoNegadoException;
import br.com.ifba.usuario.exception.DadosInvalidosException;
import br.com.ifba.usuario.repositorio.CurriculoAnexoRepository;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

// regras do curriculo anexado: so PDF, ate 5 MB, e quem pode ver
@Slf4j
@Service
@RequiredArgsConstructor
public class CurriculoService implements CurriculoIService {

    private final CurriculoAnexoRepository repository;

    @Override
    public CurriculoAnexo anexar(Usuario usuario, String nomeArquivo, byte[] conteudo) {
        log.info("Anexando currículo de: {}", usuario.getLogin());
        if (nomeArquivo == null || !nomeArquivo.toLowerCase().endsWith(".pdf")) {
            throw recusar("Envie um arquivo PDF.");
        }
        if (conteudo == null || conteudo.length == 0) {
            throw recusar("O arquivo está vazio.");
        }
        if (conteudo.length > TAMANHO_MAXIMO_BYTES) {
            throw recusar("O arquivo passa de 5 MB.");
        }
        if (!pareceUmPdf(conteudo)) {
            throw recusar("O arquivo não é um PDF válido.");
        }
        CurriculoAnexo anexo = comResultado("Não foi possível consultar o currículo.",
                () -> repository.findByUsuarioId(usuario.getId())).orElseGet(CurriculoAnexo::new);
        anexo.setUsuarioId(usuario.getId());
        anexo.setNomeArquivo(nomeArquivo);
        anexo.setTamanho(conteudo.length);
        anexo.setConteudo(conteudo);
        anexo.setEnviadoEm(LocalDateTime.now());
        CurriculoAnexo salvo = comResultado("Não foi possível salvar o currículo.", () -> repository.save(anexo));
        log.info("Currículo anexado: {} ({} bytes)", salvo.getNomeArquivo(), salvo.getTamanho());
        return salvo;
    }

    @Override
    public CurriculoAnexo visualizar(Usuario ator, Long usuarioId) {
        boolean ehAdmin = ator != null && ator.getPerfil() == Perfil.ADMIN;
        boolean ehODono = ator != null && ator.getId() != null && ator.getId().equals(usuarioId);
        if (!ehAdmin && !ehODono) {
            log.warn("Acesso negado ao currículo do usuário {}", usuarioId);
            throw new AcessoNegadoException();
        }
        return comResultado("Não foi possível consultar o currículo.",
                () -> repository.findByUsuarioId(usuarioId))
                .orElseThrow(() -> recusar("Este usuário ainda não anexou currículo."));
    }

    @Override
    public Set<Long> usuariosComCurriculo() {
        return new HashSet<>(comResultado("Não foi possível listar os currículos.",
                repository::findIdsDeUsuariosComCurriculo));
    }

    // todo PDF comeca com os bytes %PDF: confere o conteudo, e nao so o nome do arquivo
    private boolean pareceUmPdf(byte[] c) {
        return c.length >= 4 && c[0] == '%' && c[1] == 'P' && c[2] == 'D' && c[3] == 'F';
    }

    private DadosInvalidosException recusar(String motivo) {
        log.warn("Currículo recusado: {}", motivo);
        return new DadosInvalidosException(motivo);
    }

    private <T> T comResultado(String mensagem, Supplier<T> operacao) {
        try {
            return operacao.get();
        } catch (RuntimeException e) {
            log.error("Falha de persistência: {}", mensagem, e);
            throw new FalhaPersistenciaException(mensagem, e);
        }
    }
}
