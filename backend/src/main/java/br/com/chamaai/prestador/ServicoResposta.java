package br.com.chamaai.prestador;

import java.math.BigDecimal;

public record ServicoResposta(Long id, String nome, TipoCobranca tipoCobranca, BigDecimal valor) {

    public static ServicoResposta de(Servico s) {
        return new ServicoResposta(s.getId(), s.getNome(), s.getTipoCobranca(), s.getValor());
    }
}
