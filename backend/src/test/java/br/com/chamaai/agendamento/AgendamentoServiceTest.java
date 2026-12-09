package br.com.chamaai.agendamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.prestador.PerfilPrestadorRepository;
import br.com.chamaai.prestador.Servico;
import br.com.chamaai.prestador.ServicoRepository;
import br.com.chamaai.prestador.StatusPerfil;
import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
class AgendamentoServiceTest {

    static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    static final LocalDate FUTURO = LocalDate.of(2026, 12, 14);
    static final long PRESTADOR = 10L;
    static final long CONTRATANTE = 20L;

    @Mock AgendamentoRepository agendamentos;
    @Mock PerfilPrestadorRepository perfis;
    @Mock ServicoRepository servicos;
    @Mock UsuarioRepository usuarios;
    @Mock DisponibilidadeService disponibilidade;

    AgendamentoService service;
    Usuario prestador;
    Usuario contratante;
    PerfilPrestador perfil;
    Servico servico;

    @BeforeEach
    void preparar() {
        Clock agora = Clock.fixed(LocalDateTime.of(2026, 12, 7, 9, 30).atZone(ZONA).toInstant(), ZONA);
        service = new AgendamentoService(agendamentos, perfis, servicos, usuarios, disponibilidade, agora);
        prestador = usuario(PRESTADOR, "Prestador Teste");
        contratante = usuario(CONTRATANTE, "Contratante Teste");
        perfil = new PerfilPrestador();
        perfil.setId(1L);
        perfil.setUsuario(prestador);
        perfil.setStatus(StatusPerfil.PUBLICADO);
        servico = new Servico();
        servico.setId(5L);
        servico.setPerfil(perfil);
        servico.setNome("Instalação de tomadas");
    }

    private Usuario usuario(long id, String nome) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome(nome);
        u.setAtivo(true);
        return u;
    }

    private Agendamento agendamento(StatusAgendamento status, LocalDate data, String hora) {
        Agendamento a = new Agendamento();
        a.setId(100L);
        a.setPerfil(perfil);
        a.setContratante(contratante);
        a.setServico(servico);
        a.setData(data);
        a.setHoraInicio(LocalTime.parse(hora));
        a.setHoraFim(LocalTime.parse(hora).plusHours(1));
        a.setStatus(status);
        return a;
    }

    private AgendamentoRequisicao pedido() {
        return new AgendamentoRequisicao(1L, 5L, FUTURO, "09:00", "  Sítio Boa Vista  ");
    }

    private Agendamento existente(Agendamento a) {
        when(agendamentos.buscarCompleto(100L)).thenReturn(Optional.of(a));
        return a;
    }

    private void semSobreposicao(boolean existe) {
        when(agendamentos.existeSobreposicao(anyLong(), any(LocalDate.class), any(LocalTime.class),
                any(LocalTime.class), eq(StatusAgendamento.CONFIRMADO), anyLong())).thenReturn(existe);
    }

    @Test
    void criar_valido_ficaPendenteComHoraFimDeUmaHora() {
        when(perfis.findById(1L)).thenReturn(Optional.of(perfil));
        when(servicos.findByIdAndPerfilIdAndAtivoTrue(5L, 1L)).thenReturn(Optional.of(servico));
        when(disponibilidade.horariosLivres(1L, FUTURO)).thenReturn(List.of(LocalTime.of(9, 0)));
        when(usuarios.getReferenceById(CONTRATANTE)).thenReturn(contratante);
        when(agendamentos.save(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        AgendamentoResposta r = service.criar(CONTRATANTE, pedido());

        assertEquals(StatusAgendamento.PENDENTE, r.status());
        assertEquals("09:00", r.horaInicio());
        assertEquals("10:00", r.horaFim());
        assertEquals("CONTRATANTE", r.papel());
        assertEquals("Sítio Boa Vista", r.observacoes());
    }

    @Test
    void criar_prestadorInexistente_retorna404() {
        when(perfis.findById(1L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.criar(CONTRATANTE, pedido()));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void criar_prestadorSuspenso_retorna404() {
        perfil.setStatus(StatusPerfil.SUSPENSO);
        when(perfis.findById(1L)).thenReturn(Optional.of(perfil));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.criar(CONTRATANTE, pedido()));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void criar_comOProprioPrestador_retorna400() {
        when(perfis.findById(1L)).thenReturn(Optional.of(perfil));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.criar(PRESTADOR, pedido()));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void criar_servicoDeOutroPrestador_retorna400() {
        when(perfis.findById(1L)).thenReturn(Optional.of(perfil));
        when(servicos.findByIdAndPerfilIdAndAtivoTrue(5L, 1L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.criar(CONTRATANTE, pedido()));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void criar_horarioForaDosLivres_retorna400() {
        when(perfis.findById(1L)).thenReturn(Optional.of(perfil));
        when(servicos.findByIdAndPerfilIdAndAtivoTrue(5L, 1L)).thenReturn(Optional.of(servico));
        when(disponibilidade.horariosLivres(1L, FUTURO)).thenReturn(List.of());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.criar(CONTRATANTE, pedido()));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void confirmar_pendenteSemConflito_viraConfirmado() {
        existente(agendamento(StatusAgendamento.PENDENTE, FUTURO, "09:00"));
        semSobreposicao(false);
        when(agendamentos.saveAndFlush(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(StatusAgendamento.CONFIRMADO, service.confirmar(PRESTADOR, 100L).status());
    }

    @Test
    void confirmar_comOutroConfirmadoNoHorario_retorna409() {
        existente(agendamento(StatusAgendamento.PENDENTE, FUTURO, "09:00"));
        semSobreposicao(true);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.confirmar(PRESTADOR, 100L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void confirmar_quemNaoEstaPendente_retorna409() {
        existente(agendamento(StatusAgendamento.CANCELADO, FUTURO, "09:00"));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.confirmar(PRESTADOR, 100L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void confirmar_horarioQueJaPassou_retorna400() {
        existente(agendamento(StatusAgendamento.PENDENTE, LocalDate.of(2026, 12, 6), "09:00"));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.confirmar(PRESTADOR, 100L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void confirmar_peloContratante_retorna403() {
        existente(agendamento(StatusAgendamento.PENDENTE, FUTURO, "09:00"));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.confirmar(CONTRATANTE, 100L));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }

    @Test
    void confirmar_porQuemNaoParticipa_retorna404() {
        existente(agendamento(StatusAgendamento.PENDENTE, FUTURO, "09:00"));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.confirmar(99L, 100L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void recusar_pendente_viraRecusado() {
        existente(agendamento(StatusAgendamento.PENDENTE, FUTURO, "09:00"));
        when(agendamentos.save(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(StatusAgendamento.RECUSADO, service.recusar(PRESTADOR, 100L).status());
    }

    @Test
    void cancelar_peloContratanteAntesDoHorario_viraCancelado() {
        existente(agendamento(StatusAgendamento.CONFIRMADO, FUTURO, "09:00"));
        when(agendamentos.save(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(StatusAgendamento.CANCELADO, service.cancelar(CONTRATANTE, 100L).status());
    }

    @Test
    void cancelar_depoisDoHorario_retorna400() {
        existente(agendamento(StatusAgendamento.CONFIRMADO, LocalDate.of(2026, 12, 7), "08:00"));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.cancelar(CONTRATANTE, 100L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void cancelar_servicoConcluido_retorna409() {
        existente(agendamento(StatusAgendamento.CONCLUIDO, FUTURO, "09:00"));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.cancelar(PRESTADOR, 100L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void concluir_confirmado_viraConcluido() {
        existente(agendamento(StatusAgendamento.CONFIRMADO, FUTURO, "09:00"));
        when(agendamentos.save(any(Agendamento.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(StatusAgendamento.CONCLUIDO, service.concluir(PRESTADOR, 100L).status());
    }

    @Test
    void concluir_pendente_retorna409() {
        existente(agendamento(StatusAgendamento.PENDENTE, FUTURO, "09:00"));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.concluir(PRESTADOR, 100L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void listar_marcaOPapelDeQuemConsulta() {
        when(agendamentos.listarDoUsuario(PRESTADOR))
                .thenReturn(List.of(agendamento(StatusAgendamento.PENDENTE, FUTURO, "09:00")));
        assertEquals("PRESTADOR", service.listar(PRESTADOR).get(0).papel());
    }
}
