package br.com.chamaai.prestador;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PerfilRequisicao(
        @Schema(example = "1")
        @NotNull(message = "Informe a categoria") Long categoriaId,
        @Schema(description = "Opcional. Se cidade e uf forem informados, eles têm prioridade.")
        Long cidadeId,
        @Schema(example = "São Vicente do Seridó")
        @Size(max = 100, message = "Nome da cidade muito longo") String cidade,
        @Schema(example = "PB")
        @Size(max = 2, message = "A UF deve ter 2 letras") String uf,
        @Schema(example = "Instalações elétricas residenciais e rurais")
        @Size(max = 1000, message = "A descrição deve ter até 1000 caracteres") String descricao,
        @Schema(example = "Cidade e sítios próximos")
        @Size(max = 200, message = "Região atendida muito longa") String regiaoAtendida,
        @Schema(example = "true") Boolean exibirWhatsapp) {
}
