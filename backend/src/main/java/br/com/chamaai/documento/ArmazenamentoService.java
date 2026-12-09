package br.com.chamaai.documento;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ArmazenamentoService {

    private final Path raiz;

    public ArmazenamentoService(@Value("${app.armazenamento.diretorio}") String diretorio) {
        this.raiz = Path.of(diretorio).toAbsolutePath().normalize();
    }

    public String salvar(InputStream conteudo, String extensao) {
        String nome = UUID.randomUUID() + "." + extensao;
        try {
            Files.createDirectories(raiz);
            Files.copy(conteudo, raiz.resolve(nome), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RegraDeNegocioException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Não foi possível guardar o arquivo. Tente novamente");
        }
        return nome;
    }

    public Resource carregar(String nome) {
        Path arquivo = raiz.resolve(nome).normalize();
        if (!arquivo.startsWith(raiz) || !Files.isReadable(arquivo)) {
            throw new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Arquivo não encontrado");
        }
        return new PathResource(arquivo);
    }
}
