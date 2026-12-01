package br.com.chamaai.catalogo;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import java.text.Normalizer;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class CidadeService {

    private final CidadeRepository cidades;

    public CidadeService(CidadeRepository cidades) {
        this.cidades = cidades;
    }

    public Cidade resolver(Long id, String nome, String uf) {
        boolean temNome = nome != null && !nome.isBlank() && uf != null && !uf.isBlank();
        if (temNome) {
            String alvo = normalizar(nome);
            return cidades.findByUf(uf.trim().toUpperCase(Locale.ROOT)).stream()
                    .filter(c -> normalizar(c.getNome()).equals(alvo))
                    .findFirst()
                    .orElseThrow(() -> new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                            "Cidade não encontrada: confira o nome e a UF"));
        }
        if (id != null) {
            return cidades.findById(id).orElseThrow(() ->
                    new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Cidade não encontrada"));
        }
        throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Informe a cidade e a UF (ou o cidadeId)");
    }

    private static String normalizar(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
