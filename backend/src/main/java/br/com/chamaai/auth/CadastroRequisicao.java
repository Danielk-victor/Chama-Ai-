package br.com.chamaai.auth;

import br.com.chamaai.usuario.TipoUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Dados enviados no cadastro (US01 / RF01). */
public record CadastroRequisicao(
        @NotBlank(message = "Informe o nome") @Size(max = 120, message = "Nome muito longo") String nome,
        @NotBlank(message = "Informe o e-mail") @Email(message = "E-mail inválido")
        @Size(max = 150, message = "E-mail muito longo") String email,
        // BCrypt só considera os primeiros 72 bytes, por isso o limite máximo.
        @NotBlank(message = "Informe a senha")
        @Size(min = 8, max = 72, message = "A senha deve ter de 8 a 72 caracteres") String senha,
        @NotBlank(message = "Informe o WhatsApp") String telefoneWhatsapp,
        @NotNull(message = "Informe a cidade") Long cidadeId,
        @NotNull(message = "Informe o tipo de usuário") TipoUsuario tipo) {
}
