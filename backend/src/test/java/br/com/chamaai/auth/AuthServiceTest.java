package br.com.chamaai.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeRepository;
import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.usuario.TipoUsuario;
import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Testes unitários das regras de cadastro e login (RN01, RN11). Dependências simuladas com Mockito. */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UsuarioRepository usuarios;
    @Mock CidadeRepository cidades;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwt;

    AuthService service;

    @BeforeEach
    void preparar() {
        service = new AuthService(usuarios, cidades, encoder, jwt);
    }

    private CadastroRequisicao cadastro(TipoUsuario tipo) {
        return new CadastroRequisicao("Joao Silva", "  Joao@Exemplo.com ", "senha1234",
                "(83) 9 9999-0000", 1L, tipo);
    }

    @Test
    void cadastroValido_normalizaEmailTelefoneEGuardaHash() {
        when(usuarios.existsByEmail("joao@exemplo.com")).thenReturn(false);
        when(cidades.findById(1L)).thenReturn(Optional.of(new Cidade()));
        when(encoder.encode("senha1234")).thenReturn("HASH");
        when(usuarios.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UsuarioResposta resposta = service.cadastrar(cadastro(TipoUsuario.PRESTADOR));

        ArgumentCaptor<Usuario> capturado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(capturado.capture());
        assertEquals("joao@exemplo.com", capturado.getValue().getEmail());
        assertEquals("83999990000", capturado.getValue().getTelefoneWhatsapp());
        assertEquals("HASH", capturado.getValue().getSenhaHash());
        assertEquals(10L, resposta.id());
    }

    @Test
    void emailJaCadastrado_retorna409() {
        when(usuarios.existsByEmail("joao@exemplo.com")).thenReturn(true);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.cadastrar(cadastro(TipoUsuario.CONTRATANTE)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(usuarios, never()).save(any());
    }

    @Test
    void cadastroPublicoNaoCriaAdmin() {
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.cadastrar(cadastro(TipoUsuario.ADMIN)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(usuarios, never()).save(any());
    }

    @Test
    void telefoneCurtoDemais_retorna400() {
        when(usuarios.existsByEmail("joao@exemplo.com")).thenReturn(false);
        CadastroRequisicao req = new CadastroRequisicao("Joao", "joao@exemplo.com", "senha1234",
                "1234", 1L, TipoUsuario.CONTRATANTE);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class, () -> service.cadastrar(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void cidadeInexistente_retorna400() {
        when(usuarios.existsByEmail("joao@exemplo.com")).thenReturn(false);
        when(cidades.findById(1L)).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.cadastrar(cadastro(TipoUsuario.CONTRATANTE)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    private Usuario usuarioExistente(boolean ativo) {
        Usuario u = new Usuario();
        u.setId(5L);
        u.setEmail("maria@exemplo.com");
        u.setSenhaHash("HASH");
        u.setTipo(TipoUsuario.CONTRATANTE);
        u.setAtivo(ativo);
        return u;
    }

    @Test
    void loginCorreto_devolveToken() {
        Usuario u = usuarioExistente(true);
        when(usuarios.findByEmail("maria@exemplo.com")).thenReturn(Optional.of(u));
        when(encoder.matches("senha1234", "HASH")).thenReturn(true);
        when(jwt.gerarToken(u)).thenReturn("TOKEN");
        when(jwt.getExpiracaoMinutos()).thenReturn(120L);

        TokenResposta resposta = service.login(new LoginRequisicao("Maria@exemplo.com", "senha1234"));

        assertEquals("TOKEN", resposta.token());
        assertEquals(TipoUsuario.CONTRATANTE, resposta.tipo());
    }

    @Test
    void loginComSenhaErrada_retorna401() {
        when(usuarios.findByEmail("maria@exemplo.com")).thenReturn(Optional.of(usuarioExistente(true)));
        when(encoder.matches("errada123", "HASH")).thenReturn(false);
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.login(new LoginRequisicao("maria@exemplo.com", "errada123")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void loginComEmailInexistente_retorna401() {
        when(usuarios.findByEmail("ninguem@exemplo.com")).thenReturn(Optional.empty());
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.login(new LoginRequisicao("ninguem@exemplo.com", "qualquer123")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void loginDeContaDesativada_retorna401() {
        when(usuarios.findByEmail("maria@exemplo.com")).thenReturn(Optional.of(usuarioExistente(false)));
        RegraDeNegocioException ex = assertThrows(RegraDeNegocioException.class,
                () -> service.login(new LoginRequisicao("maria@exemplo.com", "senha1234")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }
}
