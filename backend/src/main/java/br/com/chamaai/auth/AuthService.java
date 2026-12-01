package br.com.chamaai.auth;

import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeService;
import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.usuario.TipoUsuario;
import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String MSG_CREDENCIAIS_INVALIDAS = "E-mail ou senha inválidos";

    private final UsuarioRepository usuarios;
    private final CidadeService cidades;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarios, CidadeService cidades,
                       PasswordEncoder encoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.cidades = cidades;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UsuarioResposta cadastrar(CadastroRequisicao req) {
        if (req.tipo() == TipoUsuario.ADMIN) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                    "Tipo de usuário não permitido no cadastro");
        }
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (usuarios.existsByEmail(email)) {
            throw new RegraDeNegocioException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        String telefone = req.telefoneWhatsapp().replaceAll("\\D", "");
        if (telefone.length() < 10 || telefone.length() > 13) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                    "WhatsApp inválido: informe o DDD e o número");
        }
        Cidade cidade = cidades.resolver(req.cidadeId(), req.cidade(), req.uf());

        Usuario usuario = new Usuario();
        usuario.setNome(req.nome().trim());
        usuario.setEmail(email);
        usuario.setSenhaHash(encoder.encode(req.senha()));
        usuario.setTelefoneWhatsapp(telefone);
        usuario.setTipo(req.tipo());
        usuario.setCidade(cidade);
        return UsuarioResposta.de(usuarios.save(usuario));
    }

    @Transactional(readOnly = true)
    public TokenResposta login(LoginRequisicao req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarios.findByEmail(email)
                .filter(Usuario::isAtivo)
                .filter(u -> encoder.matches(req.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new RegraDeNegocioException(
                        HttpStatus.UNAUTHORIZED, MSG_CREDENCIAIS_INVALIDAS));
        return new TokenResposta(jwtService.gerarToken(usuario), usuario.getTipo(),
                jwtService.getExpiracaoMinutos());
    }

    @Transactional(readOnly = true)
    public UsuarioResposta buscarPorId(Long id) {
        return usuarios.findById(id).map(UsuarioResposta::de).orElseThrow(() ->
                new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }
}
