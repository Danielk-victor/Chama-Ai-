package br.com.chamaai.admin;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejeicaoRequisicao(
        @Schema(example = "Foto do documento ilegível. Envie uma imagem mais nítida.")
        @NotBlank(message = "Informe o motivo da rejeição")
        @Size(max = 300, message = "O motivo deve ter até 300 caracteres") String motivo) {
}
