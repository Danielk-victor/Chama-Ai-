package br.com.chamaai.agendamento;

public record MensagemResposta(Long id, Long remetenteId, String remetenteNome, String texto,
                               String enviadaEm, boolean minha) {
}
