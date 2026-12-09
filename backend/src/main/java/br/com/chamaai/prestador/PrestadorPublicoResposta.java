package br.com.chamaai.prestador;

import java.util.List;

public record PrestadorPublicoResposta(Long id, String nome, Long categoriaId, String categoriaNome,
                                       Long cidadeId, String cidadeNome, String uf, String descricao,
                                       String regiaoAtendida, boolean verificado, String whatsapp,
                                       List<ServicoResposta> servicos) {

    static PrestadorPublicoResposta de(PerfilPrestador p, List<ServicoResposta> servicos, boolean comWhatsapp) {
        return new PrestadorPublicoResposta(p.getId(), p.getUsuario().getNome(),
                p.getCategoria().getId(), p.getCategoria().getNome(),
                p.getCidade().getId(), p.getCidade().getNome(), p.getCidade().getUf(),
                p.getDescricao(), p.getRegiaoAtendida(), p.getStatus() == StatusPerfil.PUBLICADO,
                comWhatsapp && p.isExibirWhatsapp() ? comDdi(p.getUsuario().getTelefoneWhatsapp()) : null,
                servicos);
    }

    private static String comDdi(String telefone) {
        String digitos = telefone == null ? "" : telefone.replaceAll("\\D", "");
        if (digitos.isEmpty()) {
            return null;
        }
        return digitos.length() <= 11 ? "55" + digitos : digitos;
    }
}
