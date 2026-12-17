package br.com.ifba.usuario.service;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import br.com.ifba.usuario.entity.Usuario;
import java.util.Set;

// contrato das regras do curriculo anexado
public interface CurriculoIService {

    long TAMANHO_MAXIMO_BYTES = 5L * 1024 * 1024;

    // guarda o PDF do usuario; um novo anexo substitui o anterior
    CurriculoAnexo anexar(Usuario usuario, String nomeArquivo, byte[] conteudo);

    // o ADM ve o curriculo de qualquer usuario; o usuario comum ve so o proprio
    CurriculoAnexo visualizar(Usuario ator, Long usuarioId);

    // ids dos usuarios que ja anexaram curriculo
    Set<Long> usuariosComCurriculo();
}
