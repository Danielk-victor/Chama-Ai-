package br.com.chamaai.agendamento;

import br.com.chamaai.auth.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestador/disponibilidade")
public class DisponibilidadeController {

    private final DisponibilidadeService service;

    public DisponibilidadeController(DisponibilidadeService service) {
        this.service = service;
    }

    @GetMapping
    public DisponibilidadeSemanal listar(@AuthenticationPrincipal UsuarioLogado logado) {
        return service.listar(logado.id());
    }

    @PutMapping
    public DisponibilidadeSemanal salvar(@AuthenticationPrincipal UsuarioLogado logado,
                                         @Valid @RequestBody DisponibilidadeSemanal pedido) {
        return service.salvar(logado.id(), pedido);
    }
}
