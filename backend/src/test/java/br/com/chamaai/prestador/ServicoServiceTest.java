package br.com.chamaai.prestador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/** Testes unitários da regra de valor dos serviços (RF04). */
@ExtendWith(MockitoExtension.class)
class ServicoServiceTest {

    @Mock PerfilPrestadorRepository perfis;
    @Mock ServicoRepository servicos;

    ServicoService service;

    @BeforeEach
    void preparar() {
        service = new ServicoService(perfis, servicos);
    }

    private void usuarioComPerfil() {
        PerfilPrestador perfil = new PerfilPrestador();
        perfil.setId(3L);
        when(perfis.findByUsuarioId(1L)).thenReturn(Optional.of(perfil));
    }

    private void salvarDevolveOMesmo() {
        when(servicos.save(any(Servico.class))).thenAnswer(inv -> {
            Servico s = inv.getArgument(0);
            s.setId(9L);
            return s;
        });
    }

    @Test
    void servicoPorHoraComValor_ehCriado() {
        usuarioComPerfil();
        salvarDevolveOMesmo();
        ServicoResposta r = service.criar(1L,
                new ServicoRequisicao("  Instalação de tomadas ", TipoCobranca.HORA, new BigDecimal("80.00")));
        assertEquals("Instalação de tomadas", r.nome());
        assertEquals(new BigDecimal("80.00"), r.valor());
    }

    @Test
    void servicoPorHoraSemValor_retorna400() {
        usuarioComPerfil();
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.criar(1L, new ServicoRequisicao("Reparo", TipoCobranca.HORA, null)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(servicos, never()).save(any());
    }

    @Test
    void servicoComValorZero_retorna400() {
        usuarioComPerfil();
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.criar(1L, new ServicoRequisicao("Reparo", TipoCobranca.FIXO, BigDecimal.ZERO)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void servicoACombinar_ignoraOValorInformado() {
        usuarioComPerfil();
        salvarDevolveOMesmo();
        ServicoResposta r = service.criar(1L,
                new ServicoRequisicao("Visita técnica", TipoCobranca.A_COMBINAR, new BigDecimal("50")));
        assertNull(r.valor());
    }

    @Test
    void semPerfilCriado_retorna400() {
        when(perfis.findByUsuarioId(1L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.criar(1L, new ServicoRequisicao("Reparo", TipoCobranca.FIXO, BigDecimal.TEN)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void removerServico_apenasDesativa() {
        usuarioComPerfil();
        Servico s = new Servico();
        s.setId(9L);
        when(servicos.findByIdAndPerfilIdAndAtivoTrue(9L, 3L)).thenReturn(Optional.of(s));
        service.remover(1L, 9L);
        assertEquals(false, s.isAtivo());
        verify(servicos).save(s);
    }

    @Test
    void servicoDeOutroPrestador_retorna404() {
        usuarioComPerfil();
        when(servicos.findByIdAndPerfilIdAndAtivoTrue(99L, 3L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.remover(1L, 99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
