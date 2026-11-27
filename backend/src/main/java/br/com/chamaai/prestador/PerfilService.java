package br.com.chamaai.prestador;

import br.com.chamaai.catalogo.Categoria;
import br.com.chamaai.catalogo.CategoriaRepository;
import br.com.chamaai.catalogo.Cidade;
import br.com.chamaai.catalogo.CidadeRepository;
import br.com.chamaai.compartilhado.RegraDeNegocioException;
import br.com.chamaai.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras do perfil profissional (US03 / RF03). */
@Service
public class PerfilService {

    private final PerfilPrestadorRepository perfis;
    private final UsuarioRepository usuarios;
    private final CategoriaRepository categorias;
    private final CidadeRepository cidades;

    public PerfilService(PerfilPrestadorRepository perfis, UsuarioRepository usuarios,
                         CategoriaRepository categorias, CidadeRepository cidades) {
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

    /** Cria o perfil na primeira chamada e o atualiza nas seguintes (PUT idempotente). */
    @Transactional
    public PerfilResposta salvar(Long usuarioId, PerfilRequisicao req) {
        Categoria categoria = categorias.findById(req.categoriaId())
                .filter(Categoria::isAtiva)
                .orElseThrow(() -> new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Categoria inválida"));
        Cidade cidade = cidades.findById(req.cidadeId()).orElseThrow(() ->
                new RegraDeNegocioException(HttpStatus.BAD_REQUEST, "Cidade não encontrada"));

        PerfilPrestador perfil = perfis.findByUsuarioId(usuarioId).orElseGet(() -> {
            PerfilPrestador novo = new PerfilPrestador();
            novo.setUsuario(usuarios.getReferenceById(usuarioId));
            return novo;
        });
        perfil.setCategoria(categoria);
        perfil.setCidade(cidade);
        perfil.setDescricao(req.descricao());
        perfil.setRegiaoAtendida(req.regiaoAtendida());
        // Se o campo não vier no JSON, mantém o valor atual (padrão: exibir).
        if (req.exibirWhatsapp() != null) {
            perfil.setExibirWhatsapp(req.exibirWhatsapp());
        }
        // O status continua RASCUNHO. A publicação (RN03/RN14) depende da aprovação do documento: Etapa 5.
        return PerfilResposta.de(perfis.save(perfil));
    }
}
