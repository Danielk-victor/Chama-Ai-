package br.com.chamaai.agendamento;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record DisponibilidadeSemanal(
        @NotNull(message = "Informe as faixas")
        @Size(max = 50, message = "No máximo 50 faixas") List<@Valid FaixaDisponibilidade> faixas) {
}
