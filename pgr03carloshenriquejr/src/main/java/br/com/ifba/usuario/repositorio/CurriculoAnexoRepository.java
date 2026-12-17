package br.com.ifba.usuario.repositorio;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

// o Spring Data gera a implementacao; aqui so entra o que o CurriculoService usa
public interface CurriculoAnexoRepository extends Repository<CurriculoAnexo, Long> {

    // id nulo insere; id existente atualiza (e assim que um novo anexo substitui o antigo)
    <S extends CurriculoAnexo> S save(S anexo);

    Optional<CurriculoAnexo> findByUsuarioId(Long usuarioId);

    // so os ids: a listagem do ADM nao precisa carregar os arquivos
    @Query("select a.usuarioId from CurriculoAnexo a")
    List<Long> findIdsDeUsuariosComCurriculo();
}
