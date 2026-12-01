package br.com.chamaai.auth;

import br.com.chamaai.usuario.TipoUsuario;

public record TokenResposta(String token, TipoUsuario tipo, long expiraEmMinutos) {
}
