package br.com.chamaai.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.chamaai.usuario.TipoUsuario;
import br.com.chamaai.usuario.Usuario;
import org.junit.jupiter.api.Test;

/** Testes unitários do JwtService (Etapa 3). Sem Spring: instancia a classe direto. */
class JwtServiceTest {

    private static final String SEGREDO = "segredo-de-teste-com-mais-de-32-caracteres-123456";

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setId(7L);
        u.setTipo(TipoUsuario.PRESTADOR);
        return u;
    }

    @Test
    void tokenValido_devolveOIdDoUsuario() {
        JwtService jwt = new JwtService(SEGREDO, 120);
        String token = jwt.gerarToken(usuario());
        assertEquals(7L, jwt.lerIdDoUsuario(token).orElseThrow());
    }

    @Test
    void tokenAdulterado_naoEhAceito() {
        JwtService jwt = new JwtService(SEGREDO, 120);
        String token = jwt.gerarToken(usuario());
        String adulterado = token.substring(0, token.length() - 2) + "xx";
        assertTrue(jwt.lerIdDoUsuario(adulterado).isEmpty());
    }

    @Test
    void tokenExpirado_naoEhAceito() {
        // Validade negativa: o token já nasce vencido.
        JwtService jwt = new JwtService(SEGREDO, -1);
        String token = jwt.gerarToken(usuario());
        assertTrue(jwt.lerIdDoUsuario(token).isEmpty());
    }

    @Test
    void tokenAssinadoComOutroSegredo_naoEhAceito() {
        String token = new JwtService(SEGREDO, 120).gerarToken(usuario());
        JwtService outro = new JwtService("outro-segredo-de-teste-com-mais-de-32-caracteres", 120);
        assertTrue(outro.lerIdDoUsuario(token).isEmpty());
    }

    @Test
    void textoQualquer_naoEhAceito() {
        assertTrue(new JwtService(SEGREDO, 120).lerIdDoUsuario("isto-nao-e-um-jwt").isEmpty());
    }
}
