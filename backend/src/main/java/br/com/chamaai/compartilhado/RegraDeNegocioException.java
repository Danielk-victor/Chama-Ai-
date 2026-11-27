package br.com.chamaai.compartilhado;

import org.springframework.http.HttpStatus;

/**
 * Exceção lançada pelos Services quando uma regra de negócio (RN) é violada.
 * Carrega o status HTTP que deve ser devolvido ao cliente (400, 401, 404, 409...).
 */
public class RegraDeNegocioException extends RuntimeException {

    private final HttpStatus status;

    public RegraDeNegocioException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
