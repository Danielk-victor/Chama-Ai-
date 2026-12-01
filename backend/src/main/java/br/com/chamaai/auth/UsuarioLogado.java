package br.com.chamaai.auth;

import br.com.chamaai.usuario.TipoUsuario;

public record UsuarioLogado(Long id, String email, TipoUsuario tipo) {
}
