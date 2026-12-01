package br.com.chamaai.auth;

import br.com.chamaai.usuario.TipoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CadastroRequisicao(
        @Schema(example = "João Silva")
        @NotBlank(message = "Informe o nome") @Size(max = 120, message = "Nome muito longo") String nome,
        @Schema(example = "joao@exemplo.com")
        @NotBlank(message = "Informe o e-mail") @Email(message = "E-mail inválido")
        @Size(max = 150, message = "E-mail muito longo") String email,
        @Schema(example = "senha1234")
        @NotBlank(message = "Informe a senha")
        @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres") String senha,
        @Schema(example = "(83) 9 9999-0000")
        @NotBlank(message = "Informe o WhatsApp") String telefoneWhatsapp,
        @Schema(description = "Opcional. Se cidade e uf forem informados, eles têm prioridade.")
        Long cidadeId,
        @Schema(example = "São Vicente do Seridó")
        @Size(max = 100, message = "Nome da cidade muito longo") String cidade,
        @Schema(example = "PB")
        @Size(max = 2, message = "A UF deve ter 2 letras") String uf,
        @Schema(example = "PRESTADOR")
        @NotNull(message = "Informe o tipo de usuário") TipoUsuario tipo) {
}
