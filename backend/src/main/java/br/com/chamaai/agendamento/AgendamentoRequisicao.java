package br.com.chamaai.agendamento;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record AgendamentoRequisicao(
        @Schema(example = "1", description = "id do prestador (o mesmo da busca pública)")
        @NotNull(message = "Informe o prestador") Long prestadorId,
        @Schema(example = "1")
        @NotNull(message = "Informe o serviço") Long servicoId,
        @Schema(example = "2026-12-14", type = "string", format = "date")
        @NotNull(message = "Informe a data") LocalDate data,
        @Schema(example = "09:00")
        @NotNull(message = "Informe o horário")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Use o formato HH:mm") String horaInicio,
        @Schema(example = "Sítio Boa Vista, 3 tomadas na cozinha.")
        @Size(max = 500, message = "As observações devem ter até 500 caracteres") String observacoes) {
}
