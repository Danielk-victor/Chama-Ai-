package br.com.chamaai.documento;

import br.com.chamaai.auth.UsuarioLogado;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/prestador/documento")
public class DocumentoController {

    private final DocumentoService service;

    public DocumentoController(DocumentoService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoResposta enviar(@AuthenticationPrincipal UsuarioLogado logado,
                                    @RequestParam TipoDocumento tipo,
                                    @RequestParam boolean consentimento,
                                    @RequestParam(name = "arquivo", required = false) MultipartFile arquivo) {
        return service.enviar(logado.id(), tipo, consentimento, arquivo);
    }

    @GetMapping
    public DocumentoResposta status(@AuthenticationPrincipal UsuarioLogado logado) {
        return service.status(logado.id());
    }
}
