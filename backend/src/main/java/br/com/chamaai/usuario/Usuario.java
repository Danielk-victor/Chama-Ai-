package br.com.chamaai.usuario;

import br.com.chamaai.catalogo.Cidade;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Usuário do sistema (contratante, prestador ou administrador). Tabela usuario. */
@Entity
@Table(name = "usuario")
@Getter @Setter @NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    // RN01: o e-mail é único no sistema (guardado sempre em minúsculas).
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Nunca guardamos a senha, apenas o hash BCrypt.
    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;

    // Somente dígitos, com DDD (ex.: 83999990000).
    @Column(name = "telefone_whatsapp", nullable = false, length = 20)
    private String telefoneWhatsapp;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoUsuario tipo;

    // RN11: contas desativadas não conseguem acessar o sistema.
    @Column(nullable = false)
    private boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cidade_id", nullable = false)
    private Cidade cidade;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm = Instant.now();
}
