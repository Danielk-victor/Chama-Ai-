package br.com.chamaai.prestador;

public record PerfilResposta(Long id, Long categoriaId, String categoriaNome, Long cidadeId,
                             String cidadeNome, String descricao, String regiaoAtendida,
                             boolean exibirWhatsapp, StatusPerfil status) {

    public static PerfilResposta de(PerfilPrestador p) {
        return new PerfilResposta(p.getId(), p.getCategoria().getId(), p.getCategoria().getNome(),
                p.getCidade().getId(), p.getCidade().getNome(), p.getDescricao(),
                p.getRegiaoAtendida(), p.isExibirWhatsapp(), p.getStatus());
    }
}
