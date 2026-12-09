package br.com.chamaai.admin;

import br.com.chamaai.auth.UsuarioLogado;
import br.com.chamaai.documento.StatusDocumento;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/documentos")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping
    public List<DocumentoAdminResposta> listar(@RequestParam(required = false) StatusDocumento status) {
        return service.listar(status);
    }

    @GetMapping("/{id}/arquivo")
    public ResponseEntity<Resource> arquivo(@PathVariable Long id) {
        AdminService.ArquivoDocumento arquivo = service.arquivo(id);
        return ResponseEntity.ok()
                .contentType(tipoDe(arquivo.nome()))
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(arquivo.nome()).build().toString())
                .body(arquivo.recurso());
    }

    @PatchMapping("/{id}/aprovar")
    public DocumentoAdminResposta aprovar(@AuthenticationPrincipal UsuarioLogado logado, @PathVariable Long id) {
        return service.aprovar(logado.id(), id);
    }

    @PatchMapping("/{id}/rejeitar")
    public DocumentoAdminResposta rejeitar(@AuthenticationPrincipal UsuarioLogado logado,
                                           @PathVariable Long id,
                                           @Valid @RequestBody RejeicaoRequisicao req) {
        return service.rejeitar(logado.id(), id, req.motivo());
    }

    private static MediaType tipoDe(String nome) {
        if (nome.endsWith(".pdf")) {
            return MediaType.APPLICATION_PDF;
        }
        if (nome.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        return MediaType.IMAGE_JPEG;
    }
}
