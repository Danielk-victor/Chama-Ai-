package br.com.chamaai.prestador;

import br.com.chamaai.auth.UsuarioLogado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Área do prestador: gerencia o próprio perfil e serviços.
 * O acesso é restrito ao perfil PRESTADOR pelo SecurityConfig; o id do usuário vem sempre do token,
 * nunca da URL, para que ninguém consiga editar os dados de outra pessoa.
 */
@RestController
@RequestMapping("/api/prestador")
public class PrestadorController {

    private final PerfilService perfilService;
    private final ServicoService servicoService;

    public PrestadorController(PerfilService perfilService, ServicoService servicoService) {
        this.perfilService = perfilService;
        this.servicoService = servicoService;
    }

    @GetMapping("/perfil")
    public PerfilResposta obterPerfil(@AuthenticationPrincipal UsuarioLogado logado) {
        return perfilService.obter(logado.id());
    }

    @PutMapping("/perfil")
    public PerfilResposta salvarPerfil(@AuthenticationPrincipal UsuarioLogado logado,
                                       @Valid @RequestBody PerfilRequisicao req) {
        return perfilService.salvar(logado.id(), req);
    }

    @GetMapping("/servicos")
    public List<ServicoResposta> listarServicos(@AuthenticationPrincipal UsuarioLogado logado) {
        return servicoService.listar(logado.id());
    }

    @PostMapping("/servicos")
    @ResponseStatus(HttpStatus.CREATED)
    public ServicoResposta criarServico(@AuthenticationPrincipal UsuarioLogado logado,
                                        @Valid @RequestBody ServicoRequisicao req) {
        return servicoService.criar(logado.id(), req);
    }

    @PutMapping("/servicos/{id}")
    public ServicoResposta atualizarServico(@AuthenticationPrincipal UsuarioLogado logado,
                                            @PathVariable Long id,
                                            @Valid @RequestBody ServicoRequisicao req) {
        return servicoService.atualizar(logado.id(), id, req);
    }

    @DeleteMapping("/servicos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerServico(@AuthenticationPrincipal UsuarioLogado logado, @PathVariable Long id) {
        servicoService.remover(logado.id(), id);
    }
}
