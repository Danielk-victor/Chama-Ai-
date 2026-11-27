package br.com.chamaai.auth;

import br.com.chamaai.usuario.TipoUsuario;
import br.com.chamaai.usuario.Usuario;

/** Dados públicos do usuário. Nunca inclui a senha nem o hash. */
public record UsuarioResposta(Long id, String nome, String email, TipoUsuario tipo) {

    public static UsuarioResposta de(Usuario u) {
        return new UsuarioResposta(u.getId(), u.getNome(), u.getEmail(), u.getTipo());
    }
}
