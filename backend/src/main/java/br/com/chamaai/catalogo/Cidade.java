package br.com.chamaai.catalogo;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Cidade atendida pela plataforma (tabela cidade). Usada em cadastros e filtros de busca. */
@Entity
@Table(name = "cidade")
@Getter @Setter @NoArgsConstructor
public class Cidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // A coluna é CHAR(2) no PostgreSQL. O JdbcTypeCode evita erro na validação do esquema (ddl-auto=validate).
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(nullable = false, length = 2)
    private String uf;
}
