package br.com.chamaai.documento;

public record DocumentoResposta(Long id, TipoDocumento tipoDocumento, StatusDocumento status,
                                String motivoRejeicao, String enviadoEm) {

    public static DocumentoResposta de(DocumentoIdentificacao d) {
        return new DocumentoResposta(d.getId(), d.getTipoDocumento(), d.getStatus(),
                d.getMotivoRejeicao(), d.getEnviadoEm().toString());
    }
}
