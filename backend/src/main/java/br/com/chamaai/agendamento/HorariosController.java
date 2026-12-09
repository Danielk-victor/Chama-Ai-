package br.com.chamaai.agendamento;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.prestador.PerfilPrestadorRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestadores")
public class HorariosController {

    private final DisponibilidadeService service;
    private final PerfilPrestadorRepository perfis;

    public HorariosController(DisponibilidadeService service, PerfilPrestadorRepository perfis) {
        this.service = service;
        this.perfis = perfis;
    }

    @GetMapping("/{id}/horarios")
    public HorariosResposta horarios(@PathVariable Long id,
                                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        if (!perfis.existsById(id)) {
            throw new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Prestador não encontrado");
        }
        List<String> livres = service.horariosLivres(id, data).stream()
                .map(h -> h.format(DisponibilidadeService.HORA)).toList();
        return new HorariosResposta(data.toString(), livres);
    }

    @GetMapping("/{id}/disponibilidade")
    public DisponibilidadeSemanal disponibilidade(@PathVariable Long id) {
        if (!perfis.existsById(id)) {
            throw new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Prestador não encontrado");
        }
        return service.faixasDoPerfil(id);
    }
}
