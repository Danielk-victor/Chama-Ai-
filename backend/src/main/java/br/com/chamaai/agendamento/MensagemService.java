package br.com.chamaai.agendamento;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MensagemService {

    private static final int LIMITE_POR_CONSULTA = 200;

    private final MensagemRepository mensagens;
    private final AgendamentoRepository agendamentos;
    private final UsuarioRepository usuarios;
    private final Clock clock;

    public MensagemService(MensagemRepository mensagens, AgendamentoRepository agendamentos,
                           UsuarioRepository usuarios, Clock clock) {
        this.mensagens = mensagens;
        this.agendamentos = agendamentos;
        this.usuarios = usuarios;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<MensagemResposta> listar(Long usuarioId, Long agendamentoId, Long depois) {
        participante(usuarioId, agendamentoId);
        return mensagens.listar(agendamentoId, depois == null ? 0L : depois, PageRequest.of(0, LIMITE_POR_CONSULTA))
                .stream()
                .map(m -> new MensagemResposta(m.getId(), m.getRemetente().getId(), m.getRemetente().getNome(),
                        m.getTexto(), m.getCriadoEm().toString(), m.getRemetente().getId().equals(usuarioId)))
                .toList();
    }

    @Transactional
    public MensagemResposta enviar(Long usuarioId, Long agendamentoId, String texto) {
        Agendamento a = participante(usuarioId, agendamentoId);
        if (a.getStatus() != StatusAgendamento.PENDENTE && a.getStatus() != StatusAgendamento.CONFIRMADO) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT, "A conversa está encerrada");
        }
        String limpo = texto == null ? "" : texto.trim();
        if (limpo.isEmpty() || limpo.length() > 1000) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "A mensagem deve ter de 1 a 1000 caracteres");
        }
        Mensagem m = new Mensagem();
        m.setAgendamento(a);
        m.setRemetente(usuarios.getReferenceById(usuarioId));
        m.setTexto(limpo);
        m.setCriadoEm(Instant.now(clock));
        Mensagem salva = mensagens.save(m);
        String nome = usuarioId.equals(a.getContratante().getId())
                ? a.getContratante().getNome() : a.getPerfil().getUsuario().getNome();
        return new MensagemResposta(salva.getId(), usuarioId, nome, salva.getTexto(),
                salva.getCriadoEm().toString(), true);
    }

    private Agendamento participante(Long usuarioId, Long agendamentoId) {
        Agendamento a = agendamentos.buscarCompleto(agendamentoId).orElseThrow(MensagemService::naoEncontrado);
        boolean participa = a.getContratante().getId().equals(usuarioId)
                || a.getPerfil().getUsuario().getId().equals(usuarioId);
        if (!participa) {
            throw naoEncontrado();
        }
        return a;
    }

    private static RegraDeNegocioException naoEncontrado() {
        return new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Agendamento não encontrado");
    }
}
