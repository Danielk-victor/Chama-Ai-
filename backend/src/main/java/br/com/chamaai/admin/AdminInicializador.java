package br.com.chamaai.admin;

import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeRepository;
import br.com.chamaai.usuario.TipoUsuario;
import br.com.chamaai.usuario.Usuario;
import br.com.chamaai.usuario.UsuarioRepository;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInicializador implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdminInicializador.class);

    private final UsuarioRepository usuarios;
    private final CidadeRepository cidades;
    private final PasswordEncoder encoder;
    private final String email;
    private final String senha;
    private final String nome;

    public AdminInicializador(UsuarioRepository usuarios, CidadeRepository cidades, PasswordEncoder encoder,
                              @Value("${app.admin.email:}") String email,
                              @Value("${app.admin.senha:}") String senha,
                              @Value("${app.admin.nome:Administrador}") String nome) {
        this.usuarios = usuarios;
        this.cidades = cidades;
        this.encoder = encoder;
        this.email = email;
        this.senha = senha;
        this.nome = nome;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || senha.length() < 8) {
            LOG.info("Administrador não configurado: defina ADMIN_EMAIL e ADMIN_SENHA (mínimo de 8 caracteres)");
            return;
        }
        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);
        Optional<Usuario> existente = usuarios.findByEmail(emailNormalizado);
        if (existente.isPresent()) {
            if (existente.get().getTipo() == TipoUsuario.ADMIN) {
                LOG.info("Administrador já existe: {}", emailNormalizado);
            } else {
                LOG.warn("O e-mail {} já pertence a um usuário que não é administrador. Defina outro ADMIN_EMAIL", emailNormalizado);
            }
            return;
        }
        Optional<Cidade> cidade = cidades.findAllByOrderByNomeAsc().stream().findFirst();
        if (cidade.isEmpty()) {
            LOG.warn("Administrador não criado: nenhuma cidade cadastrada");
            return;
        }
        Usuario admin = new Usuario();
        admin.setNome(nome);
        admin.setEmail(emailNormalizado);
        admin.setSenhaHash(encoder.encode(senha));
        admin.setTelefoneWhatsapp("00000000000");
        admin.setTipo(TipoUsuario.ADMIN);
        admin.setCidade(cidade.get());
        usuarios.save(admin);
        LOG.info("Administrador criado: {}", emailNormalizado);
    }
}
