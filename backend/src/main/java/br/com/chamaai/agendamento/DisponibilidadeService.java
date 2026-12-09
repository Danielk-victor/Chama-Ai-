package br.com.chamaai.agendamento;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.prestador.PerfilPrestadorRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DisponibilidadeService {

    static final Duration DURACAO = Duration.ofHours(1);
    static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final PerfilPrestadorRepository perfis;
    private final DisponibilidadeRepository disponibilidades;
    private final AgendamentoRepository agendamentos;
    private final Clock clock;

    public DisponibilidadeService(PerfilPrestadorRepository perfis, DisponibilidadeRepository disponibilidades,
                                  AgendamentoRepository agendamentos, Clock clock) {
        this.perfis = perfis;
        this.disponibilidades = disponibilidades;
        this.agendamentos = agendamentos;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public DisponibilidadeSemanal listar(Long usuarioId) {
        return faixasDoPerfil(perfilDoUsuario(usuarioId).getId());
    }

    @Transactional(readOnly = true)
    public DisponibilidadeSemanal faixasDoPerfil(Long perfilId) {
        List<FaixaDisponibilidade> faixas = disponibilidades
                .findByPerfilIdOrderByDiaSemanaAscHoraInicioAsc(perfilId).stream()
                .map(d -> new FaixaDisponibilidade((int) d.getDiaSemana(),
                        d.getHoraInicio().format(HORA), d.getHoraFim().format(HORA)))
                .toList();
        return new DisponibilidadeSemanal(faixas);
    }

    @Transactional
    public DisponibilidadeSemanal salvar(Long usuarioId, DisponibilidadeSemanal pedido) {
        PerfilPrestador perfil = perfilDoUsuario(usuarioId);
        List<Disponibilidade> novas = new ArrayList<>();
        for (FaixaDisponibilidade f : pedido.faixas()) {
            LocalTime inicio = LocalTime.parse(f.horaInicio());
            LocalTime fim = LocalTime.parse(f.horaFim());
            if (!fim.isAfter(inicio)) {
                throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                        "A hora final deve ser maior que a inicial");
            }
            Disponibilidade d = new Disponibilidade();
            d.setPerfil(perfil);
            d.setDiaSemana(f.diaSemana().shortValue());
            d.setHoraInicio(inicio);
            d.setHoraFim(fim);
            novas.add(d);
        }
        validarSemSobreposicao(novas);
        disponibilidades.apagarDoPerfil(perfil.getId());
        disponibilidades.saveAll(novas);
        return listarOrdenado(novas);
    }

    @Transactional(readOnly = true)
    public List<LocalTime> horariosLivres(Long perfilId, LocalDate data) {
        LocalDateTime agora = LocalDateTime.now(clock);
        if (data.isBefore(agora.toLocalDate())) {
            return List.of();
        }
        List<Disponibilidade> faixas = disponibilidades.findByPerfilIdAndDiaSemanaOrderByHoraInicioAsc(
                perfilId, (short) data.getDayOfWeek().getValue());
        List<Agendamento> confirmados = agendamentos.findByPerfilIdAndDataAndStatus(
                perfilId, data, StatusAgendamento.CONFIRMADO);
        List<LocalTime> livres = new ArrayList<>();
        for (Disponibilidade faixa : faixas) {
            LocalTime inicio = faixa.getHoraInicio();
            while (inicio.plus(DURACAO).isAfter(inicio) && !inicio.plus(DURACAO).isAfter(faixa.getHoraFim())) {
                LocalTime ini = inicio;
                LocalTime fim = inicio.plus(DURACAO);
                boolean futuro = LocalDateTime.of(data, ini).isAfter(agora);
                boolean ocupado = confirmados.stream()
                        .anyMatch(a -> a.getHoraInicio().isBefore(fim) && a.getHoraFim().isAfter(ini));
                if (futuro && !ocupado) {
                    livres.add(ini);
                }
                inicio = fim;
            }
        }
        return livres;
    }

    private void validarSemSobreposicao(List<Disponibilidade> faixas) {
        List<Disponibilidade> ordenadas = faixas.stream()
                .sorted(Comparator.comparing(Disponibilidade::getDiaSemana).thenComparing(Disponibilidade::getHoraInicio))
                .toList();
        for (int i = 1; i < ordenadas.size(); i++) {
            Disponibilidade anterior = ordenadas.get(i - 1);
            Disponibilidade atual = ordenadas.get(i);
            if (anterior.getDiaSemana() == atual.getDiaSemana()
                    && atual.getHoraInicio().isBefore(anterior.getHoraFim())) {
                throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                        "Há faixas de horário sobrepostas no mesmo dia");
            }
        }
    }

    private DisponibilidadeSemanal listarOrdenado(List<Disponibilidade> lista) {
        return new DisponibilidadeSemanal(lista.stream()
                .sorted(Comparator.comparing(Disponibilidade::getDiaSemana).thenComparing(Disponibilidade::getHoraInicio))
                .map(d -> new FaixaDisponibilidade((int) d.getDiaSemana(),
                        d.getHoraInicio().format(HORA), d.getHoraFim().format(HORA)))
                .toList());
    }

    private PerfilPrestador perfilDoUsuario(Long usuarioId) {
        return perfis.findByUsuarioId(usuarioId).orElseThrow(() -> new RegraDeNegocioException(
                HttpStatus.BAD_REQUEST, "Crie seu perfil antes de definir a disponibilidade"));
    }
}
