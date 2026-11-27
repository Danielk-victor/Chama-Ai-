package br.com.chamaai.auth;

import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Lê o cabeçalho "Authorization: Bearer <token>", valida o token e, se estiver tudo certo,
 * marca a requisição como autenticada. Se o token faltar ou for inválido, a requisição segue
 * sem autenticação e as regras do SecurityConfig respondem 401.
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarios;

    public JwtAuthFilter(JwtService jwtService, UsuarioRepository usuarios) {
        this.jwtService = jwtService;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecalho = request.getHeader("Authorization");
        if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
            String token = cabecalho.substring(7);
            jwtService.lerIdDoUsuario(token)
                    .flatMap(usuarios::findById)
                    // RN11: usuário desativado perde o acesso mesmo com token ainda válido.
                    .filter(Usuario::isAtivo)
                    .ifPresent(u -> {
                        UsuarioLogado principal = new UsuarioLogado(u.getId(), u.getEmail(), u.getTipo());
                        // O perfil de acesso vem do banco (não do token), então mudanças valem na hora.
                        var autenticacao = new UsernamePasswordAuthenticationToken(principal, null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + u.getTipo().name())));
                        SecurityContextHolder.getContext().setAuthentication(autenticacao);
                    });
        }
        chain.doFilter(request, response);
    }
}
