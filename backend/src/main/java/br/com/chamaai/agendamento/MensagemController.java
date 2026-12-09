package br.com.chamaai.agendamento;

import br.com.chamaai.auth.UsuarioLogado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agendamentos/{agendamentoId}/mensagens")
public class MensagemController {

    private final MensagemService service;

    public MensagemController(MensagemService service) {
        this.service = service;
    }

    @GetMapping
    public List<MensagemResposta> listar(@AuthenticationPrincipal UsuarioLogado logado,
                                         @PathVariable Long agendamentoId,
                                         @RequestParam(defaultValue = "0") Long depois) {
        return service.listar(logado.id(), agendamentoId, depois);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MensagemResposta enviar(@AuthenticationPrincipal UsuarioLogado logado,
                                   @PathVariable Long agendamentoId,
                                   @Valid @RequestBody MensagemRequisicao req) {
        return service.enviar(logado.id(), agendamentoId, req.texto());
    }
}
