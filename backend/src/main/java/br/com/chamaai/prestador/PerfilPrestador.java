package br.com.chamaai.prestador;

import br.com.chamaai.catalogo.Categoria;
import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "perfil_prestador")
@Getter @Setter @NoArgsConstructor
public class PerfilPrestador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cidade_id", nullable = false)
    private Cidade cidade;

    @Column(columnDefinition = "text")
    private String descricao;

    @Column(name = "regiao_atendida", length = 200)
    private String regiaoAtendida;

    @Column(name = "foto_caminho", length = 255)
    private String fotoCaminho;

    @Column(name = "exibir_whatsapp", nullable = false)
    private boolean exibirWhatsapp = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusPerfil status = StatusPerfil.RASCUNHO;
}
