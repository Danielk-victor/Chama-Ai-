package br.com.chamaai.agendamento;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MensagemRequisicao(
        @Schema(example = "Olá! Posso levar a escada que o senhor pediu?")
        @NotBlank(message = "Escreva a mensagem")
        @Size(max = 1000, message = "A mensagem deve ter até 1000 caracteres") String texto) {
}
