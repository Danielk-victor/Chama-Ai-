package br.com.chamaai.prestador;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Dados para cadastrar ou editar um serviço (US07 / RF04). */
public record ServicoRequisicao(
        @NotBlank(message = "Informe o nome do serviço") @Size(max = 100, message = "Nome muito longo") String nome,
        @NotNull(message = "Informe o tipo de cobrança") TipoCobranca tipoCobranca,
        // numeric(10,2): até 8 dígitos inteiros e 2 decimais. A regra "obrigatório exceto A_COMBINAR" fica no Service.
        @Digits(integer = 8, fraction = 2, message = "Valor inválido") BigDecimal valor) {
}
