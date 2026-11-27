package br.com.chamaai.auth;

import br.com.chamaai.usuario.TipoUsuario;

/** Resposta do login: o front-end guarda o token e o envia em "Authorization: Bearer ...". */
public record TokenResposta(String token, TipoUsuario tipo, long expiraEmMinutos) {
}
