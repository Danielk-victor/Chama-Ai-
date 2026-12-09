package br.com.chamaai.agendamento;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record FaixaDisponibilidade(
        @Schema(example = "1", description = "1 = segunda-feira ... 7 = domingo")
        @NotNull(message = "Informe o dia da semana")
        @Min(value = 1, message = "Dia da semana de 1 a 7") @Max(value = 7, message = "Dia da semana de 1 a 7") Integer diaSemana,
        @Schema(example = "08:00")
        @NotNull(message = "Informe a hora inicial")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Use o formato HH:mm") String horaInicio,
        @Schema(example = "17:00")
        @NotNull(message = "Informe a hora final")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "Use o formato HH:mm") String horaFim) {
}
