package br.com.chamaai.prestador;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dados para criar ou editar o perfil do prestador (US03 / RF03). */
public record PerfilRequisicao(
        @NotNull(message = "Informe a categoria") Long categoriaId,
        @NotNull(message = "Informe a cidade") Long cidadeId,
        @Size(max = 1000, message = "A descrição deve ter até 1000 caracteres") String descricao,
        @Size(max = 200, message = "Região atendida muito longa") String regiaoAtendida,
        Boolean exibirWhatsapp) {
}
