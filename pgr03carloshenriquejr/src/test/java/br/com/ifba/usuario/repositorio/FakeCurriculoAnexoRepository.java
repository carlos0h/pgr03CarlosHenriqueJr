package br.com.ifba.usuario.repositorio;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// duble de teste: guarda os anexos numa lista em memoria, sem banco
public class FakeCurriculoAnexoRepository implements CurriculoAnexoRepository {

    private final List<CurriculoAnexo> anexos = new ArrayList<>();
    private long proximoId = 1;

    @Override
    public <S extends CurriculoAnexo> S save(S anexo) {
        if (anexo.getId() == null) {
            anexo.setId(proximoId++);
            anexos.add(anexo);
            return anexo;
        }
        for (int i = 0; i < anexos.size(); i++) {
            if (anexos.get(i).getId().equals(anexo.getId())) {
                anexos.set(i, anexo);
                return anexo;
            }
        }
        anexos.add(anexo);
        return anexo;
    }

    @Override
    public Optional<CurriculoAnexo> findByUsuarioId(Long usuarioId) {
        return anexos.stream().filter(a -> a.getUsuarioId().equals(usuarioId)).findFirst();
    }

    @Override
    public List<Long> findIdsDeUsuariosComCurriculo() {
        return anexos.stream().map(CurriculoAnexo::getUsuarioId).toList();
    }

    // apoio dos testes (nao faz parte do contrato do repositorio)
    public int total() {
        return anexos.size();
    }
}
