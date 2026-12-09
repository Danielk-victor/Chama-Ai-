package br.com.chamaai.documento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.prestador.PerfilPrestadorRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class DocumentoServiceTest {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1', '.', '4'};

    @Mock DocumentoRepository documentos;
    @Mock PerfilPrestadorRepository perfis;
    @Mock ArmazenamentoService armazenamento;

    DocumentoService service;
    PerfilPrestador perfil;

    @BeforeEach
    void preparar() {
        Clock relogio = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        service = new DocumentoService(documentos, perfis, armazenamento, relogio);
        perfil = new PerfilPrestador();
        perfil.setId(5L);
    }

    private MockMultipartFile arquivo(byte[] conteudo) {
        return new MockMultipartFile("arquivo", "doc-ficticio", "application/octet-stream", conteudo);
    }

    private void perfilExiste() {
        when(perfis.findByUsuarioId(1L)).thenReturn(Optional.of(perfil));
    }

    private void salvarDevolveOMesmo() {
        when(armazenamento.salvar(any(), any())).thenReturn("guardado.png");
        when(documentos.save(any(DocumentoIdentificacao.class))).thenAnswer(inv -> {
            DocumentoIdentificacao d = inv.getArgument(0);
            d.setId(7L);
            return d;
        });
    }

    private DocumentoIdentificacao anterior(StatusDocumento status) {
        DocumentoIdentificacao d = new DocumentoIdentificacao();
        d.setId(3L);
        d.setStatus(status);
        return d;
    }

    @Test
    void semConsentimento_retorna400() {
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(1L, TipoDocumento.RG, false, arquivo(PNG)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(armazenamento, never()).salvar(any(), any());
    }

    @Test
    void semPerfilCriado_retorna400() {
        when(perfis.findByUsuarioId(1L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(1L, TipoDocumento.RG, true, arquivo(PNG)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void arquivoVazio_retorna400() {
        perfilExiste();
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(1L, TipoDocumento.RG, true, arquivo(new byte[0])));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void formatoNaoSuportado_retorna400() {
        perfilExiste();
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(1L, TipoDocumento.RG, true, arquivo("texto qualquer".getBytes())));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(armazenamento, never()).salvar(any(), any());
    }

    @Test
    void arquivoMaiorQue5Mb_retorna413() {
        perfilExiste();
        byte[] grande = new byte[(int) DocumentoService.TAMANHO_MAXIMO + 1];
        System.arraycopy(PNG, 0, grande, 0, PNG.length);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(1L, TipoDocumento.RG, true, arquivo(grande)));
        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, ex.getStatus());
    }

    @Test
    void pngValido_ficaEmAnaliseComConsentimentoRegistrado() {
        perfilExiste();
        when(documentos.findFirstByPerfilIdOrderByIdDesc(5L)).thenReturn(Optional.empty());
        salvarDevolveOMesmo();
        DocumentoResposta r = service.enviar(1L, TipoDocumento.CNH, true, arquivo(PNG));
        assertEquals(StatusDocumento.EM_ANALISE, r.status());
        assertEquals(TipoDocumento.CNH, r.tipoDocumento());
        verify(armazenamento).salvar(any(), eq("png"));
    }

    @Test
    void jpgEPdfSaoAceitos() {
        perfilExiste();
        when(documentos.findFirstByPerfilIdOrderByIdDesc(5L)).thenReturn(Optional.empty());
        salvarDevolveOMesmo();
        service.enviar(1L, TipoDocumento.RG, true, arquivo(JPG));
        service.enviar(1L, TipoDocumento.RG, true, arquivo(PDF));
        verify(armazenamento).salvar(any(), eq("jpg"));
        verify(armazenamento).salvar(any(), eq("pdf"));
    }

    @Test
    void documentoJaEmAnalise_retorna409() {
        perfilExiste();
        when(documentos.findFirstByPerfilIdOrderByIdDesc(5L))
                .thenReturn(Optional.of(anterior(StatusDocumento.EM_ANALISE)));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(1L, TipoDocumento.RG, true, arquivo(PNG)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void documentoJaAprovado_retorna409() {
        perfilExiste();
        when(documentos.findFirstByPerfilIdOrderByIdDesc(5L))
                .thenReturn(Optional.of(anterior(StatusDocumento.APROVADO)));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(1L, TipoDocumento.RG, true, arquivo(PNG)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void reenvioDepoisDeRejeitado_ehPermitido() {
        perfilExiste();
        when(documentos.findFirstByPerfilIdOrderByIdDesc(5L))
                .thenReturn(Optional.of(anterior(StatusDocumento.REJEITADO)));
        salvarDevolveOMesmo();
        DocumentoResposta r = service.enviar(1L, TipoDocumento.RG, true, arquivo(PNG));
        assertEquals(StatusDocumento.EM_ANALISE, r.status());
    }

    @Test
    void statusSemDocumento_retorna404() {
        perfilExiste();
        when(documentos.findFirstByPerfilIdOrderByIdDesc(5L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.status(1L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void statusRejeitado_trazOMotivo() {
        perfilExiste();
        DocumentoIdentificacao d = anterior(StatusDocumento.REJEITADO);
        d.setTipoDocumento(TipoDocumento.RG);
        d.setMotivoRejeicao("Imagem ilegível");
        when(documentos.findFirstByPerfilIdOrderByIdDesc(5L)).thenReturn(Optional.of(d));
        DocumentoResposta r = service.status(1L);
        assertEquals(StatusDocumento.REJEITADO, r.status());
        assertEquals("Imagem ilegível", r.motivoRejeicao());
    }
}
