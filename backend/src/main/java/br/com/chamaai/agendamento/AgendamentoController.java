package br.com.chamaai.agendamento;

import br.com.chamaai.auth.UsuarioLogado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResposta criar(@AuthenticationPrincipal UsuarioLogado logado,
                                     @Valid @RequestBody AgendamentoRequisicao req) {
        return service.criar(logado.id(), req);
    }

    @GetMapping
    public List<AgendamentoResposta> listar(@AuthenticationPrincipal UsuarioLogado logado) {
        return service.listar(logado.id());
    }

    @GetMapping("/{id}")
    public AgendamentoResposta obter(@AuthenticationPrincipal UsuarioLogado logado, @PathVariable Long id) {
        return service.obter(logado.id(), id);
    }

    @PatchMapping("/{id}/confirmar")
    public AgendamentoResposta confirmar(@AuthenticationPrincipal UsuarioLogado logado, @PathVariable Long id) {
        return service.confirmar(logado.id(), id);
    }

    @PatchMapping("/{id}/recusar")
    public AgendamentoResposta recusar(@AuthenticationPrincipal UsuarioLogado logado, @PathVariable Long id) {
        return service.recusar(logado.id(), id);
    }

    @PatchMapping("/{id}/cancelar")
    public AgendamentoResposta cancelar(@AuthenticationPrincipal UsuarioLogado logado, @PathVariable Long id) {
        return service.cancelar(logado.id(), id);
    }

    @PatchMapping("/{id}/concluir")
    public AgendamentoResposta concluir(@AuthenticationPrincipal UsuarioLogado logado, @PathVariable Long id) {
        return service.concluir(logado.id(), id);
    }
}
