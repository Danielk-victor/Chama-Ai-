package br.com.chamaai.admin;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.documento.ArmazenamentoService;
import br.com.chamaai.documento.DocumentoIdentificacao;
import br.com.chamaai.documento.DocumentoRepository;
import br.com.chamaai.documento.StatusDocumento;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.prestador.StatusPerfil;
import br.com.chamaai.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    public record ArquivoDocumento(Resource recurso, String nome) {}

    private final DocumentoRepository documentos;
    private final UsuarioRepository usuarios;
    private final ArmazenamentoService armazenamento;
    private final Clock clock;

    public AdminService(DocumentoRepository documentos, UsuarioRepository usuarios,
                        ArmazenamentoService armazenamento, Clock clock) {
        this.documentos = documentos;
        this.usuarios = usuarios;
        this.armazenamento = armazenamento;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<DocumentoAdminResposta> listar(StatusDocumento status) {
        StatusDocumento filtro = status == null ? StatusDocumento.EM_ANALISE : status;
        return documentos.listarPorStatus(filtro).stream().map(DocumentoAdminResposta::de).toList();
    }

    @Transactional(readOnly = true)
    public ArquivoDocumento arquivo(Long id) {
        String nome = documento(id).getCaminhoArquivo();
        return new ArquivoDocumento(armazenamento.carregar(nome), nome);
    }

    @Transactional
    public DocumentoAdminResposta aprovar(Long adminId, Long id) {
        DocumentoIdentificacao d = documentoEmAnalise(id);
        d.setStatus(StatusDocumento.APROVADO);
        d.setMotivoRejeicao(null);
        registrarAnalise(d, adminId);
        PerfilPrestador perfil = d.getPerfil();
        if (perfil.getStatus() == StatusPerfil.RASCUNHO) {
            perfil.setStatus(StatusPerfil.PUBLICADO);
        }
        return DocumentoAdminResposta.de(documentos.save(d));
    }

    @Transactional
    public DocumentoAdminResposta rejeitar(Long adminId, Long id, String motivo) {
        String limpo = motivo == null ? "" : motivo.trim();
        if (limpo.isEmpty()) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Informe o motivo da rejeição");
        }
        if (limpo.length() > 300) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "O motivo deve ter até 300 caracteres");
        }
        DocumentoIdentificacao d = documentoEmAnalise(id);
        d.setStatus(StatusDocumento.REJEITADO);
        d.setMotivoRejeicao(limpo);
        registrarAnalise(d, adminId);
        return DocumentoAdminResposta.de(documentos.save(d));
    }

    private void registrarAnalise(DocumentoIdentificacao d, Long adminId) {
        d.setAnalisadoEm(Instant.now(clock));
        d.setAnalisadoPor(usuarios.getReferenceById(adminId));
    }

    private DocumentoIdentificacao documentoEmAnalise(Long id) {
        DocumentoIdentificacao d = documento(id);
        if (d.getStatus() != StatusDocumento.EM_ANALISE) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT, "Este documento já foi analisado");
        }
        return d;
    }

    private DocumentoIdentificacao documento(Long id) {
        return documentos.buscarCompleto(id).orElseThrow(() ->
                new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Documento não encontrado"));
    }
}
