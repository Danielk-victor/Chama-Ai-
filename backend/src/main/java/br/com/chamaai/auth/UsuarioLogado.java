package br.com.chamaai.auth;

import br.com.chamaai.usuario.TipoUsuario;

/** Dados mínimos do usuário autenticado, disponíveis nos controllers via @AuthenticationPrincipal. */
public record UsuarioLogado(Long id, String email, TipoUsuario tipo) {
}
