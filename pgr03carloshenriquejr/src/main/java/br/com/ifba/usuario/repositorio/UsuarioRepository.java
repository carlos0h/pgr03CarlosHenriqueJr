package br.com.ifba.usuario.repositorio;

import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.enums.Perfil;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

// o Spring Data gera a implementacao desta interface; aqui so entra o que o UsuarioService usa
public interface UsuarioRepository extends Repository<Usuario, Long> {

    // id nulo insere; id existente atualiza
    <S extends Usuario> S save(S usuario);

    boolean existsById(Long id);

    void deleteById(Long id);

    List<Usuario> findAllByOrderByIdAsc();

    // consultas derivadas: o Spring monta o SQL a partir do NOME do metodo
    List<Usuario> findByNomeContainingIgnoreCaseOrderByNomeAsc(String texto);

    boolean existsByLogin(String login);

    boolean existsByLoginAndIdNot(String login, Long id);

    Optional<Usuario> findByLogin(String login);

    long countByPerfil(Perfil perfil);

    // o nome derivado (findByNomeContainingIgnoreCaseOrLoginContainingIgnoreCaseOrderByNomeAsc) seria ilegivel: JPQL
    @Query("""
            select u from Usuario u
            where lower(u.nome) like lower(concat('%', :texto, '%'))
               or lower(u.login) like lower(concat('%', :texto, '%'))
            order by u.nome asc
            """)
    List<Usuario> buscarPorNomeOuLogin(@Param("texto") String texto);
}
