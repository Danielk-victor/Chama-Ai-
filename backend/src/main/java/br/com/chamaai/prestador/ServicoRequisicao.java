package br.com.chamaai.prestador;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ServicoRequisicao(
        @Schema(example = "Instalação de tomadas")
        @NotBlank(message = "Informe o nome do serviço") @Size(max = 100, message = "Nome muito longo") String nome,
        @Schema(example = "HORA")
        @NotNull(message = "Informe o tipo de cobrança") TipoCobranca tipoCobranca,
        @Schema(example = "80.00")
        @Digits(integer = 8, fraction = 2, message = "Valor inválido") BigDecimal valor) {
}
