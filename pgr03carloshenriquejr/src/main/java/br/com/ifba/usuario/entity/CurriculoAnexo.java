package br.com.ifba.usuario.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

// arquivo PDF do curriculo de um usuario; o conteudo fica fora do toString para nao poluir o log
@Entity
@Table(name = "curriculos_anexos")
@NoArgsConstructor
@ToString(exclude = "conteudo")
public class CurriculoAnexo extends PersistenceEntity {

    @Getter
    @Setter
    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Getter
    @Setter
    @Column(name = "nome_arquivo", nullable = false)
    private String nomeArquivo;

    @Getter
    @Setter
    @Column(nullable = false)
    private long tamanho;

    @Getter
    @Setter
    @Column(nullable = false)
    private byte[] conteudo;

    @Getter
    @Setter
    @Column(name = "enviado_em", nullable = false)
    private LocalDateTime enviadoEm;
}
