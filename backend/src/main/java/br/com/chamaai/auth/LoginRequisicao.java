package br.com.chamaai.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequisicao(
        @Schema(example = "joao@exemplo.com") @NotBlank(message = "Informe o e-mail") String email,
        @Schema(example = "senha1234") @NotBlank(message = "Informe a senha") String senha) {
}
