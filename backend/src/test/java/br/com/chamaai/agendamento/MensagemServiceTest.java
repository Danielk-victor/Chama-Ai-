package br.com.chamaai.agendamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class MensagemServiceTest {

    static final long PRESTADOR = 10L;
    static final long CONTRATANTE = 20L;

    @Mock MensagemRepository mensagens;
    @Mock AgendamentoRepository agendamentos;
    @Mock UsuarioRepository usuarios;

    MensagemService service;
    Usuario prestador;
    Usuario contratante;

    @BeforeEach
    void preparar() {
        Clock relogio = Clock.fixed(Instant.parse("2026-12-07T12:00:00Z"), ZoneId.of("America/Sao_Paulo"));
        service = new MensagemService(mensagens, agendamentos, usuarios, relogio);
        prestador = usuario(PRESTADOR, "Prestador Teste");
        contratante = usuario(CONTRATANTE, "Contratante Teste");
    }

    private Usuario usuario(long id, String nome) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome(nome);
        return u;
    }

    private void agendamento(StatusAgendamento status) {
        PerfilPrestador perfil = new PerfilPrestador();
        perfil.setId(1L);
        perfil.setUsuario(prestador);
        Agendamento a = new Agendamento();
        a.setId(100L);
        a.setPerfil(perfil);
        a.setContratante(contratante);
        a.setData(LocalDate.of(2026, 12, 14));
        a.setHoraInicio(LocalTime.of(9, 0));
        a.setStatus(status);
        when(agendamentos.buscarCompleto(100L)).thenReturn(Optional.of(a));
    }

    private Mensagem mensagem(long id, Usuario remetente, String texto) {
        Mensagem m = new Mensagem();
        m.setId(id);
        m.setRemetente(remetente);
        m.setTexto(texto);
        return m;
    }

    @Test
    void enviar_numAgendamentoPendente_gravaOTextoSemEspacos() {
        agendamento(StatusAgendamento.PENDENTE);
        when(usuarios.getReferenceById(CONTRATANTE)).thenReturn(contratante);
        when(mensagens.save(any(Mensagem.class))).thenAnswer(inv -> inv.getArgument(0));
        MensagemResposta r = service.enviar(CONTRATANTE, 100L, "  Posso levar a escada?  ");
        assertEquals("Posso levar a escada?", r.texto());
        assertEquals("Contratante Teste", r.remetenteNome());
        assertTrue(r.minha());
    }

    @Test
    void enviar_aposCancelamento_retorna409() {
        agendamento(StatusAgendamento.CANCELADO);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(CONTRATANTE, 100L, "Oi"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void enviar_textoSoComEspacos_retorna400() {
        agendamento(StatusAgendamento.CONFIRMADO);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(CONTRATANTE, 100L, "     "));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void enviar_porQuemNaoParticipa_retorna404() {
        agendamento(StatusAgendamento.CONFIRMADO);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.enviar(99L, 100L, "Oi"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void listar_marcaComoMinhasAsMensagensDeQuemConsulta() {
        agendamento(StatusAgendamento.CONFIRMADO);
        when(mensagens.listar(100L, 0L, PageRequest.of(0, 200)))
                .thenReturn(List.of(mensagem(1L, contratante, "Oi"), mensagem(2L, prestador, "Olá")));
        List<MensagemResposta> lista = service.listar(CONTRATANTE, 100L, 0L);
        assertTrue(lista.get(0).minha());
        assertFalse(lista.get(1).minha());
    }

    @Test
    void listar_porQuemNaoParticipa_retorna404() {
        agendamento(StatusAgendamento.CONFIRMADO);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.listar(99L, 100L, 0L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
