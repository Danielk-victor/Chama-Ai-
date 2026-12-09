package br.com.chamaai.agendamento;

public record AgendamentoResposta(Long id, Long prestadorId, String prestadorNome, Long contratanteId,
                                  String contratanteNome, Long servicoId, String servicoNome, String data,
                                  String horaInicio, String horaFim, String observacoes,
                                  StatusAgendamento status, String papel, String criadoEm) {

    static AgendamentoResposta de(Agendamento a, Long usuarioId) {
        String papel = a.getContratante().getId().equals(usuarioId) ? "CONTRATANTE" : "PRESTADOR";
        return new AgendamentoResposta(a.getId(), a.getPerfil().getId(), a.getPerfil().getUsuario().getNome(),
                a.getContratante().getId(), a.getContratante().getNome(), a.getServico().getId(),
                a.getServico().getNome(), a.getData().toString(), a.getHoraInicio().toString(),
                a.getHoraFim().toString(), a.getObservacoes(), a.getStatus(), papel, a.getCriadoEm().toString());
    }
}
