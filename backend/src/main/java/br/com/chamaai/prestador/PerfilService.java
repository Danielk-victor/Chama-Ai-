package br.com.chamaai.prestador;

import br.com.chamaai.catalogo.Categoria;
import br.com.chamaai.catalogo.CategoriaRepository;
import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeService;
import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilService {

    private final PerfilPrestadorRepository perfis;
    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final CidadeService cidades;

    public PerfilService(PerfilPrestadorRepository perfis, UsuarioRepository usuarios,
                         CategoriaRepository categorias, CidadeService cidades) {
        this.perfis = perfis;
        this.usuarios = usuarios;
        this.categorias = categorias;
        this.cidades = cidades;
    }

    @Transactional(readOnly = true)
    public PerfilResposta obter(Long usuarioId) {
        return perfis.findByUsuarioId(usuarioId).map(PerfilResposta::de).orElseThrow(() ->
                new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Perfil ainda não criado"));
    }

    @Transactional
    public PerfilResposta salvar(Long usuarioId, PerfilRequisicao req) {
        Categoria categoria = categorias.findById(req.categoriaId())
                .filter(Categoria::isAtiva)
                .orElseThrow(() -> new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Categoria inválida"));
        Cidade cidade = cidades.resolver(req.cidadeId(), req.cidade(), req.uf());

        PerfilPrestador perfil = perfis.findByUsuarioId(usuarioId).orElseGet(() -> {
            PerfilPrestador novo = new PerfilPrestador();
            novo.setUsuario(usuarios.getReferenceById(usuarioId));
            return novo;
        });
        perfil.setCategoria(categoria);
        perfil.setCidade(cidade);
        perfil.setDescricao(req.descricao());
        perfil.setRegiaoAtendida(req.regiaoAtendida());
        if (req.exibirWhatsapp() != null) {
            perfil.setExibirWhatsapp(req.exibirWhatsapp());
        }
        return PerfilResposta.de(perfis.save(perfil));
    }
}
