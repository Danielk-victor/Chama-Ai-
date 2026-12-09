package br.com.chamaai.documento;

import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.usuario.Usuario;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "documento_identificacao")
@Getter @Setter @NoArgsConstructor
public class DocumentoIdentificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "perfil_id", nullable = false)
    private PerfilPrestador perfil;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false, length = 10)
    private TipoDocumento tipoDocumento;

    @Column(name = "caminho_arquivo", nullable = false, length = 255)
    private String caminhoArquivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusDocumento status = StatusDocumento.EM_ANALISE;

    @Column(name = "motivo_rejeicao", length = 300)
    private String motivoRejeicao;

    @Column(name = "enviado_em", nullable = false, updatable = false)
    private Instant enviadoEm = Instant.now();

    @Column(name = "analisado_em")
    private Instant analisadoEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analisado_por")
    private Usuario analisadoPor;

    @Column(name = "consentimento_em", nullable = false)
    private Instant consentimentoEm;
}
