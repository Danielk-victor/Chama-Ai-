package br.com.chamaai.prestador;

/** Perfil do prestador devolvido pela API. */
public record PerfilResposta(Long id, Long categoriaId, String categoriaNome, Long cidadeId,
                             String cidadeNome, String descricao, String regiaoAtendida,
                             boolean exibirWhatsapp, StatusPerfil status) {

    /** Deve ser chamado dentro de uma transação, pois lê categoria e cidade (carregamento LAZY). */
    public static PerfilResposta de(PerfilPrestador p) {
        return new PerfilResposta(p.getId(), p.getCategoria().getId(), p.getCategoria().getNome(),
                p.getCidade().getId(), p.getCidade().getNome(), p.getDescricao(),
                p.getRegiaoAtendida(), p.isExibirWhatsapp(), p.getStatus());
    }
}
