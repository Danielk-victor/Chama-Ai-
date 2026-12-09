package br.com.chamaai.documento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;

class ArmazenamentoServiceTest {

    @TempDir Path pasta;

    @Test
    void arquivoSalvo_podeSerLido() throws IOException {
        ArmazenamentoService servico = new ArmazenamentoService(pasta.toString());
        String nome = servico.salvar(new ByteArrayInputStream(new byte[] {1, 2, 3}), "png");
        assertTrue(nome.endsWith(".png"));
        Resource recurso = servico.carregar(nome);
        assertEquals(3, recurso.contentLength());
    }

    @Test
    void nomeComCaminhoRelativo_naoSaiDaPasta() {
        ArmazenamentoService servico = new ArmazenamentoService(pasta.resolve("docs").toString());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> servico.carregar("../../etc/passwd"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void arquivoInexistente_retorna404() {
        ArmazenamentoService servico = new ArmazenamentoService(pasta.toString());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> servico.carregar("nao-existe.png"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}
