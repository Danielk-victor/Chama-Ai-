package br.com.chamaai.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.chamaai.catalogo.Categoria;
import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.documento.ArmazenamentoService;
import br.com.chamaai.documento.DocumentoIdentificacao;
import br.com.chamaai.documento.DocumentoRepository;
import br.com.chamaai.documento.StatusDocumento;
import br.com.chamaai.documento.TipoDocumento;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.prestador.StatusPerfil;
import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock DocumentoRepository documentos;
    @Mock UsuarioRepository usuarios;
    @Mock ArmazenamentoService armazenamento;

    AdminService service;
    PerfilPrestador perfil;

    @BeforeEach
    void preparar() {
        Clock relogio = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        service = new AdminService(documentos, usuarios, armazenamento, relogio);
        Usuario prestador = new Usuario();
        prestador.setId(2L);
        prestador.setNome("Prestador Teste");
        prestador.setEmail("prestador@exemplo.com");
        Categoria categoria = new Categoria();
        categoria.setNome("Eletricista");
        perfil = new PerfilPrestador();
        perfil.setId(5L);
        perfil.setUsuario(prestador);
        perfil.setCategoria(categoria);
        perfil.setStatus(StatusPerfil.RASCUNHO);
    }

    private DocumentoIdentificacao documento(StatusDocumento status) {
        DocumentoIdentificacao d = new DocumentoIdentificacao();
        d.setId(9L);
        d.setPerfil(perfil);
        d.setTipoDocumento(TipoDocumento.RG);
        d.setCaminhoArquivo("abc.png");
        d.setStatus(status);
        when(documentos.buscarCompleto(9L)).thenReturn(Optional.of(d));
        return d;
    }

    private void salvarDevolveOMesmo() {
        when(documentos.save(any(DocumentoIdentificacao.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void listarSemFiltro_usaEmAnalise() {
        DocumentoIdentificacao d = new DocumentoIdentificacao();
        d.setId(9L);
        d.setPerfil(perfil);
        d.setTipoDocumento(TipoDocumento.CNH);
        when(documentos.listarPorStatus(StatusDocumento.EM_ANALISE)).thenReturn(List.of(d));
        List<DocumentoAdminResposta> lista = service.listar(null);
        assertEquals(1, lista.size());
        assertEquals("Prestador Teste", lista.get(0).prestadorNome());
        assertEquals("Eletricista", lista.get(0).categoriaNome());
    }

    @Test
    void aprovar_publicaOPerfilERegistraQuemAnalisou() {
        DocumentoIdentificacao d = documento(StatusDocumento.EM_ANALISE);
        salvarDevolveOMesmo();
        Usuario admin = new Usuario();
        admin.setId(1L);
        when(usuarios.getReferenceById(1L)).thenReturn(admin);
        DocumentoAdminResposta r = service.aprovar(1L, 9L);
        assertEquals(StatusDocumento.APROVADO, r.status());
        assertEquals(StatusPerfil.PUBLICADO, perfil.getStatus());
        assertNotNull(d.getAnalisadoEm());
        assertEquals(admin, d.getAnalisadoPor());
    }

    @Test
    void aprovar_naoReativaPerfilSuspenso() {
        perfil.setStatus(StatusPerfil.SUSPENSO);
        documento(StatusDocumento.EM_ANALISE);
        salvarDevolveOMesmo();
        service.aprovar(1L, 9L);
        assertEquals(StatusPerfil.SUSPENSO, perfil.getStatus());
    }

    @Test
    void aprovarDocumentoJaAnalisado_retorna409() {
        documento(StatusDocumento.APROVADO);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.aprovar(1L, 9L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(documentos, never()).save(any());
    }

    @Test
    void rejeitarSemMotivo_retorna400() {
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.rejeitar(1L, 9L, "   "));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(documentos, never()).save(any());
    }

    @Test
    void rejeitarComMotivo_mantemPerfilEmRascunho() {
        DocumentoIdentificacao d = documento(StatusDocumento.EM_ANALISE);
        salvarDevolveOMesmo();
        when(usuarios.getReferenceById(1L)).thenReturn(new Usuario());
        DocumentoAdminResposta r = service.rejeitar(1L, 9L, "  Imagem ilegível ");
        assertEquals(StatusDocumento.REJEITADO, r.status());
        assertEquals("Imagem ilegível", d.getMotivoRejeicao());
        assertEquals(StatusPerfil.RASCUNHO, perfil.getStatus());
    }

    @Test
    void aprovar_limpaMotivoAnterior() {
        DocumentoIdentificacao d = documento(StatusDocumento.EM_ANALISE);
        d.setMotivoRejeicao("antigo");
        salvarDevolveOMesmo();
        when(usuarios.getReferenceById(1L)).thenReturn(new Usuario());
        service.aprovar(1L, 9L);
        assertNull(d.getMotivoRejeicao());
    }

    @Test
    void documentoInexistente_retorna404() {
        when(documentos.buscarCompleto(99L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.arquivo(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
