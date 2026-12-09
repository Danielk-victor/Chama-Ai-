package br.com.chamaai.agendamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.prestador.PerfilPrestadorRepository;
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
class DisponibilidadeServiceTest {

    static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");
    static final LocalDate SEGUNDA = LocalDate.of(2026, 12, 7);
    static final LocalDate PROXIMA_SEGUNDA = LocalDate.of(2026, 12, 14);

    @Mock PerfilPrestadorRepository perfis;
    @Mock DisponibilidadeRepository disponibilidades;
    @Mock AgendamentoRepository agendamentos;

    DisponibilidadeService service;

    @BeforeEach
    void preparar() {
        Clock agora = Clock.fixed(LocalDateTime.of(2026, 12, 7, 9, 30).atZone(ZONA).toInstant(), ZONA);
        service = new DisponibilidadeService(perfis, disponibilidades, agendamentos, agora);
    }

    private Disponibilidade faixa(String inicio, String fim) {
        Disponibilidade d = new Disponibilidade();
        d.setDiaSemana((short) 1);
        d.setHoraInicio(LocalTime.parse(inicio));
        d.setHoraFim(LocalTime.parse(fim));
        return d;
    }

    private void umaFaixa(String inicio, String fim) {
        when(disponibilidades.findByPerfilIdAndDiaSemanaOrderByHoraInicioAsc(1L, (short) 1))
                .thenReturn(List.of(faixa(inicio, fim)));
    }

    private void confirmados(LocalDate dia, List<Agendamento> lista) {
        when(agendamentos.findByPerfilIdAndDataAndStatus(1L, dia, StatusAgendamento.CONFIRMADO)).thenReturn(lista);
    }

    @Test
    void faixaDaManha_geraQuatroHorariosDeUmaHora() {
        umaFaixa("08:00", "12:00");
        confirmados(PROXIMA_SEGUNDA, List.of());
        assertEquals(List.of(LocalTime.of(8, 0), LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0)),
                service.horariosLivres(1L, PROXIMA_SEGUNDA));
    }

    @Test
    void horarioConfirmadoSaiDaLista() {
        umaFaixa("08:00", "12:00");
        Agendamento ocupado = new Agendamento();
        ocupado.setHoraInicio(LocalTime.of(9, 0));
        ocupado.setHoraFim(LocalTime.of(10, 0));
        confirmados(PROXIMA_SEGUNDA, List.of(ocupado));
        assertEquals(List.of(LocalTime.of(8, 0), LocalTime.of(10, 0), LocalTime.of(11, 0)),
                service.horariosLivres(1L, PROXIMA_SEGUNDA));
    }

    @Test
    void hoje_ignoraHorariosQueJaPassaram() {
        umaFaixa("08:00", "12:00");
        confirmados(SEGUNDA, List.of());
        assertEquals(List.of(LocalTime.of(10, 0), LocalTime.of(11, 0)), service.horariosLivres(1L, SEGUNDA));
    }

    @Test
    void dataPassada_retornaVazio() {
        assertEquals(List.of(), service.horariosLivres(1L, LocalDate.of(2026, 12, 6)));
    }

    @Test
    void diaSemFaixa_retornaVazio() {
        when(disponibilidades.findByPerfilIdAndDiaSemanaOrderByHoraInicioAsc(1L, (short) 1)).thenReturn(List.of());
        confirmados(PROXIMA_SEGUNDA, List.of());
        assertEquals(List.of(), service.horariosLivres(1L, PROXIMA_SEGUNDA));
    }

    @Test
    void faixaDeNoventaMinutos_usaSoHorariosCompletos() {
        umaFaixa("08:00", "09:30");
        confirmados(PROXIMA_SEGUNDA, List.of());
        assertEquals(List.of(LocalTime.of(8, 0)), service.horariosLivres(1L, PROXIMA_SEGUNDA));
    }

    private void perfilDoUsuario() {
        PerfilPrestador perfil = new PerfilPrestador();
        perfil.setId(1L);
        when(perfis.findByUsuarioId(10L)).thenReturn(Optional.of(perfil));
    }

    private DisponibilidadeSemanal pedido(FaixaDisponibilidade... faixas) {
        return new DisponibilidadeSemanal(List.of(faixas));
    }

    @Test
    void salvar_semPerfil_retorna400() {
        when(perfis.findByUsuarioId(10L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.salvar(10L, pedido(new FaixaDisponibilidade(1, "08:00", "12:00"))));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void salvar_horaFinalMenorQueInicial_retorna400() {
        perfilDoUsuario();
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.salvar(10L, pedido(new FaixaDisponibilidade(1, "12:00", "08:00"))));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(disponibilidades, never()).apagarDoPerfil(any());
    }

    @Test
    void salvar_faixasSobrepostasNoMesmoDia_retorna400() {
        perfilDoUsuario();
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.salvar(10L, pedido(new FaixaDisponibilidade(1, "08:00", "12:00"),
                        new FaixaDisponibilidade(1, "11:00", "15:00"))));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(disponibilidades, never()).apagarDoPerfil(any());
    }

    @Test
    void salvar_valido_substituiAsFaixasAntigas() {
        perfilDoUsuario();
        DisponibilidadeSemanal resposta = service.salvar(10L, pedido(
                new FaixaDisponibilidade(2, "14:00", "18:00"), new FaixaDisponibilidade(1, "08:00", "12:00")));
        verify(disponibilidades).apagarDoPerfil(1L);
        verify(disponibilidades).saveAll(anyList());
        assertEquals(1, resposta.faixas().get(0).diaSemana());
        assertEquals("08:00", resposta.faixas().get(0).horaInicio());
        assertEquals(2, resposta.faixas().size());
    }
}
