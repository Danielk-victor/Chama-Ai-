package br.com.chamaai.admin;

import br.com.chamaai.documento.DocumentoIdentificacao;
import br.com.chamaai.documento.StatusDocumento;
import br.com.chamaai.documento.TipoDocumento;

public record DocumentoAdminResposta(Long id, Long perfilId, String prestadorNome, String prestadorEmail,
                                     String categoriaNome, TipoDocumento tipoDocumento, StatusDocumento status,
                                     String motivoRejeicao, String enviadoEm) {

    static DocumentoAdminResposta de(DocumentoIdentificacao d) {
        return new DocumentoAdminResposta(d.getId(), d.getPerfil().getId(),
                d.getPerfil().getUsuario().getNome(), d.getPerfil().getUsuario().getEmail(),
                d.getPerfil().getCategoria().getNome(), d.getTipoDocumento(), d.getStatus(),
                d.getMotivoRejeicao(), d.getEnviadoEm().toString());
    }
}
