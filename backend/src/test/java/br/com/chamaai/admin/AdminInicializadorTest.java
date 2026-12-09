package br.com.chamaai.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeRepository;
import br.com.chamaai.usuario.TipoUsuario;
import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AdminInicializadorTest {

    @Mock UsuarioRepository usuarios;
    @Mock CidadeRepository cidades;

    PasswordEncoder encoder = new BCryptPasswordEncoder();

    private AdminInicializador com(String email, String senha) {
        return new AdminInicializador(usuarios, cidades, encoder, email, senha, "Administrador");
    }

    @Test
    void semEmailConfigurado_naoCriaNada() {
        com("", "senhaForte123").run(null);
        verify(usuarios, never()).save(any());
    }

    @Test
    void senhaCurta_naoCriaNada() {
        com("admin@exemplo.com", "123").run(null);
        verify(usuarios, never()).save(any());
    }

    @Test
    void adminJaExiste_naoDuplica() {
        Usuario admin = new Usuario();
        admin.setTipo(TipoUsuario.ADMIN);
        when(usuarios.findByEmail("admin@exemplo.com")).thenReturn(Optional.of(admin));
        com("admin@exemplo.com", "senhaForte123").run(null);
        verify(usuarios, never()).save(any());
    }

    @Test
    void emailDeUsuarioComum_naoViraAdmin() {
        Usuario comum = new Usuario();
        comum.setTipo(TipoUsuario.CONTRATANTE);
        when(usuarios.findByEmail("admin@exemplo.com")).thenReturn(Optional.of(comum));
        com("admin@exemplo.com", "senhaForte123").run(null);
        verify(usuarios, never()).save(any());
    }

    @Test
    void semCidadeCadastrada_naoCria() {
        when(usuarios.findByEmail("admin@exemplo.com")).thenReturn(Optional.empty());
        when(cidades.findAllByOrderByNomeAsc()).thenReturn(List.of());
        com("admin@exemplo.com", "senhaForte123").run(null);
        verify(usuarios, never()).save(any());
    }

    @Test
    void criaAdminComSenhaEmHash() {
        when(usuarios.findByEmail("admin@exemplo.com")).thenReturn(Optional.empty());
        when(cidades.findAllByOrderByNomeAsc()).thenReturn(List.of(new Cidade()));
        com(" Admin@Exemplo.com ", "senhaForte123").run(null);
        ArgumentCaptor<Usuario> capturado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(capturado.capture());
        Usuario admin = capturado.getValue();
        assertEquals(TipoUsuario.ADMIN, admin.getTipo());
        assertEquals("admin@exemplo.com", admin.getEmail());
        assertNotEquals("senhaForte123", admin.getSenhaHash());
        assertEquals(true, encoder.matches("senhaForte123", admin.getSenhaHash()));
    }
}
