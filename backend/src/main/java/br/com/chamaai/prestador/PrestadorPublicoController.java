package br.com.chamaai.prestador;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Rotas públicas (já liberadas no SecurityConfig: GET /api/prestadores/**). */
@RestController
@RequestMapping("/api/prestadores")
public class PrestadorPublicoController {

    private final PrestadorPublicoService service;

    public PrestadorPublicoController(PrestadorPublicoService service) {
        this.service = service;
    }

    @GetMapping
    public List<PrestadorPublicoResposta> buscar(@RequestParam(required = false) Long categoriaId,
                                                 @RequestParam(required = false) Long cidadeId) {
        return service.buscar(categoriaId, cidadeId);
    }

    @GetMapping("/{id}")
    public PrestadorPublicoResposta obter(@PathVariable Long id) {
        return service.obter(id);
    }
}
