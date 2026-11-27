package br.com.chamaai.prestador;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Serviço oferecido por um prestador, com valor de referência (tabela servico). */
@Entity
@Table(name = "servico")
@Getter @Setter @NoArgsConstructor
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "perfil_id", nullable = false)
    private PerfilPrestador perfil;

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cobranca", nullable = false, length = 15)
    private TipoCobranca tipoCobranca;

    // Nulo somente quando o tipo é A_COMBINAR.
    @Column(precision = 10, scale = 2)
    private BigDecimal valor;

    // "Excluir" um serviço apenas o desativa, para não quebrar agendamentos antigos que o referenciam.
    @Column(nullable = false)
    private boolean ativo = true;
}
