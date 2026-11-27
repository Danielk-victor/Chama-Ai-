package br.com.chamaai.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de autenticação. Controller fino: só recebe, valida e delega ao AuthService. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResposta cadastrar(@Valid @RequestBody CadastroRequisicao req) {
        return service.cadastrar(req);
    }

    @PostMapping("/login")
    public TokenResposta login(@Valid @RequestBody LoginRequisicao req) {
        return service.login(req);
    }

    /** Dados do usuário logado (exige token). */
    @GetMapping("/me")
    public UsuarioResposta me(@AuthenticationPrincipal UsuarioLogado logado) {
        return service.buscarPorId(logado.id());
    }
}
