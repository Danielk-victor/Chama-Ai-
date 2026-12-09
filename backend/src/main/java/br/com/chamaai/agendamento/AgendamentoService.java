package br.com.chamaai.agendamento;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.prestador.PerfilPrestador;
import br.com.chamaai.prestador.PerfilPrestadorRepository;
import br.com.chamaai.prestador.Servico;
import br.com.chamaai.prestador.ServicoRepository;
import br.com.chamaai.prestador.StatusPerfil;
import br.com.chamaai.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentos;
    private final PerfilPrestadorRepository perfis;
    private final ServicoRepository servicos;
    private final UsuarioRepository usuarios;
    private final DisponibilidadeService disponibilidade;
    private final Clock clock;

    public AgendamentoService(AgendamentoRepository agendamentos, PerfilPrestadorRepository perfis,
                              ServicoRepository servicos, UsuarioRepository usuarios,
                              DisponibilidadeService disponibilidade, Clock clock) {
        this.agendamentos = agendamentos;
        this.perfis = perfis;
        this.servicos = servicos;
        this.usuarios = usuarios;
        this.disponibilidade = disponibilidade;
        this.clock = clock;
    }

    @Transactional
    public AgendamentoResposta criar(Long usuarioId, AgendamentoRequisicao req) {
        PerfilPrestador perfil = perfis.findById(req.prestadorId())
                .filter(p -> p.getStatus() != StatusPerfil.SUSPENSO && p.getUsuario().isAtivo())
                .orElseThrow(() -> new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Prestador não encontrado"));
        if (perfil.getUsuario().getId().equals(usuarioId)) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                    "Você não pode agendar um serviço com você mesmo");
        }
        Servico servico = servicos.findByIdAndPerfilIdAndAtivoTrue(req.servicoId(), perfil.getId())
                .orElseThrow(() -> new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                        "Serviço inválido para este prestador"));
        LocalTime inicio = LocalTime.parse(req.horaInicio());
        if (!disponibilidade.horariosLivres(perfil.getId(), req.data()).contains(inicio)) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                    "Horário indisponível. Escolha um horário livre do prestador");
        }
        Agendamento a = new Agendamento();
        a.setPerfil(perfil);
        a.setContratante(usuarios.getReferenceById(usuarioId));
        a.setServico(servico);
        a.setData(req.data());
        a.setHoraInicio(inicio);
        a.setHoraFim(inicio.plus(DisponibilidadeService.DURACAO));
        String obs = req.observacoes() == null ? "" : req.observacoes().trim();
        a.setObservacoes(obs.isEmpty() ? null : obs);
        Instant agora = Instant.now(clock);
        a.setCriadoEm(agora);
        a.setAtualizadoEm(agora);
        return AgendamentoResposta.de(agendamentos.save(a), usuarioId);
    }

    @Transactional(readOnly = true)
    public List<AgendamentoResposta> listar(Long usuarioId) {
        return agendamentos.listarDoUsuario(usuarioId).stream()
                .map(a -> AgendamentoResposta.de(a, usuarioId)).toList();
    }

    @Transactional(readOnly = true)
    public AgendamentoResposta obter(Long usuarioId, Long id) {
        return AgendamentoResposta.de(doParticipante(usuarioId, id), usuarioId);
    }

    @Transactional
    public AgendamentoResposta confirmar(Long usuarioId, Long id) {
        Agendamento a = doPrestador(usuarioId, id);
        exigirStatus(a, StatusAgendamento.PENDENTE, "Só é possível confirmar solicitações pendentes");
        if (!inicioDe(a).isAfter(LocalDateTime.now(clock))) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Esse horário já passou");
        }
        if (agendamentos.existeSobreposicao(a.getPerfil().getId(), a.getData(), a.getHoraInicio(),
                a.getHoraFim(), StatusAgendamento.CONFIRMADO, a.getId())) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT,
                    "Você já tem outro serviço confirmado nesse horário");
        }
        a.setStatus(StatusAgendamento.CONFIRMADO);
        a.setAtualizadoEm(Instant.now(clock));
        try {
            return AgendamentoResposta.de(agendamentos.saveAndFlush(a), usuarioId);
        } catch (DataIntegrityViolationException e) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT,
                    "Você já tem outro serviço confirmado nesse horário");
        }
    }

    @Transactional
    public AgendamentoResposta recusar(Long usuarioId, Long id) {
        Agendamento a = doPrestador(usuarioId, id);
        exigirStatus(a, StatusAgendamento.PENDENTE, "Só é possível recusar solicitações pendentes");
        return mudar(a, StatusAgendamento.RECUSADO, usuarioId);
    }

    @Transactional
    public AgendamentoResposta cancelar(Long usuarioId, Long id) {
        Agendamento a = doParticipante(usuarioId, id);
        if (a.getStatus() != StatusAgendamento.PENDENTE && a.getStatus() != StatusAgendamento.CONFIRMADO) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT, "Este agendamento não pode mais ser cancelado");
        }
        if (!inicioDe(a).isAfter(LocalDateTime.now(clock))) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                    "Não é possível cancelar depois do horário marcado");
        }
        return mudar(a, StatusAgendamento.CANCELADO, usuarioId);
    }

    @Transactional
    public AgendamentoResposta concluir(Long usuarioId, Long id) {
        Agendamento a = doPrestador(usuarioId, id);
        exigirStatus(a, StatusAgendamento.CONFIRMADO, "Só é possível concluir serviços confirmados");
        return mudar(a, StatusAgendamento.CONCLUIDO, usuarioId);
    }

    private AgendamentoResposta mudar(Agendamento a, StatusAgendamento novo, Long usuarioId) {
        a.setStatus(novo);
        a.setAtualizadoEm(Instant.now(clock));
        return AgendamentoResposta.de(agendamentos.save(a), usuarioId);
    }

    private void exigirStatus(Agendamento a, StatusAgendamento esperado, String mensagem) {
        if (a.getStatus() != esperado) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT, mensagem);
        }
    }

    private LocalDateTime inicioDe(Agendamento a) {
        return LocalDateTime.of(a.getData(), a.getHoraInicio());
    }

    private Agendamento doParticipante(Long usuarioId, Long id) {
        Agendamento a = agendamentos.buscarCompleto(id).orElseThrow(AgendamentoService::naoEncontrado);
        boolean participa = a.getContratante().getId().equals(usuarioId)
                || a.getPerfil().getUsuario().getId().equals(usuarioId);
        if (!participa) {
            throw naoEncontrado();
        }
        return a;
    }

    private Agendamento doPrestador(Long usuarioId, Long id) {
        Agendamento a = doParticipante(usuarioId, id);
        if (!a.getPerfil().getUsuario().getId().equals(usuarioId)) {
            throw new RegraDeNegocioException(HttpStatus.FORBIDDEN, "Somente o prestador pode fazer isso");
        }
        return a;
    }

    private static RegraDeNegocioException naoEncontrado() {
        return new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Agendamento não encontrado");
    }
}
