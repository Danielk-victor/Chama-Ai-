package br.com.chamaai.documento;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.prestador.PerfilPrestadorRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentoService {

    public static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;

    private final DocumentoRepository documentos;
    private final PerfilPrestadorRepository perfis;
    private final ArmazenamentoService armazenamento;
    private final Clock clock;

    public DocumentoService(DocumentoRepository documentos, PerfilPrestadorRepository perfis,
                            ArmazenamentoService armazenamento, Clock clock) {
        this.documentos = documentos;
        this.perfis = perfis;
        this.armazenamento = armazenamento;
        this.clock = clock;
    }

    @Transactional
    public DocumentoResposta enviar(Long usuarioId, TipoDocumento tipo, boolean consentimento,
                                    MultipartFile arquivo) {
        if (!consentimento) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                    "É preciso aceitar o aviso de privacidade para enviar o documento");
        }
        PerfilPrestador perfil = perfis.findByUsuarioId(usuarioId).orElseThrow(() ->
                new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Crie seu perfil antes de enviar o documento"));
        documentos.findFirstByPerfilIdOrderByIdDesc(perfil.getId()).ifPresent(ultimo -> {
            if (ultimo.getStatus() == StatusDocumento.EM_ANALISE) {
                throw new RegraDeNegocioException(HttpStatus.CONFLICT, "Seu documento já está em análise");
            }
            if (ultimo.getStatus() == StatusDocumento.APROVADO) {
                throw new RegraDeNegocioException(HttpStatus.CONFLICT, "Seu documento já foi aprovado");
            }
        });
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Selecione o arquivo do documento");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new RegraDeNegocioException(HttpStatus.PAYLOAD_TOO_LARGE, "O arquivo deve ter até 5 MB");
        }
        byte[] bytes;
        try {
            bytes = arquivo.getBytes();
        } catch (IOException e) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Não foi possível ler o arquivo");
        }
        String extensao = extensaoPeloConteudo(bytes);
        String nomeGuardado = armazenamento.salvar(new ByteArrayInputStream(bytes), extensao);

        Instant agora = Instant.now(clock);
        DocumentoIdentificacao d = new DocumentoIdentificacao();
        d.setPerfil(perfil);
        d.setTipoDocumento(tipo);
        d.setCaminhoArquivo(nomeGuardado);
        d.setStatus(StatusDocumento.EM_ANALISE);
        d.setEnviadoEm(agora);
        d.setConsentimentoEm(agora);
        return DocumentoResposta.de(documentos.save(d));
    }

    @Transactional(readOnly = true)
    public DocumentoResposta status(Long usuarioId) {
        PerfilPrestador perfil = perfis.findByUsuarioId(usuarioId).orElseThrow(() ->
                new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Nenhum documento enviado"));
        return documentos.findFirstByPerfilIdOrderByIdDesc(perfil.getId()).map(DocumentoResposta::de)
                .orElseThrow(() -> new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Nenhum documento enviado"));
    }

    static String extensaoPeloConteudo(byte[] b) {
        if (b.length >= 4 && b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F') {
            return "pdf";
        }
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "png";
        }
        throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Formato inválido. Envie JPG, PNG ou PDF");
    }
}
