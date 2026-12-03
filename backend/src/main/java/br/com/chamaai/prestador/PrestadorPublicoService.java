package br.com.chamaai.prestador;

import br.com.chamaai.catalogo.CidadeRepository;
import br.com.chamaai.compartilhado.RegraDeNegocioException;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consulta pública de prestadores. Perfis SUSPENSOS e de usuários inativos nunca aparecem.
 * Enquanto a verificação de documentos (admin) não existe, {@code app.busca.incluir-rascunhos=true}
 * também lista perfis em RASCUNHO (sem o selo "verificado"). Em produção, use false.
 */
@Service
public class PrestadorPublicoService {

    private final PerfilPrestadorRepository perfis;
    private final ServicoRepository servicos;
    private final CidadeRepository cidades;
    private final Set<StatusPerfil> statusVisiveis;

    public PrestadorPublicoService(PerfilPrestadorRepository perfis, ServicoRepository servicos,
                                   CidadeRepository cidades,
                                   @Value("${app.busca.incluir-rascunhos:true}") boolean incluirRascunhos) {
        this.perfis = perfis;
        this.servicos = servicos;
        this.cidades = cidades;
        this.statusVisiveis = incluirRascunhos
                ? EnumSet.of(StatusPerfil.PUBLICADO, StatusPerfil.RASCUNHO)
                : EnumSet.of(StatusPerfil.PUBLICADO);
    }

    @Transactional(readOnly = true)
    public List<PrestadorPublicoResposta> buscar(Long categoriaId, Long cidadeId) {
        String nomeCidade = null;
        if (cidadeId != null) {
            nomeCidade = cidades.findById(cidadeId).map(c -> c.getNome()).orElse(null);
            if (nomeCidade == null) {
                return List.of();
            }
        }
        List<PerfilPrestador> encontrados = perfis.findAll(
                filtro(null, categoriaId, cidadeId, nomeCidade), Sort.by("id"));
        if (encontrados.isEmpty()) {
            return List.of();
        }
        Map<Long, List<ServicoResposta>> porPerfil = servicos
                .findByPerfilIdInAndAtivoTrueOrderByNomeAsc(encontrados.stream().map(PerfilPrestador::getId).toList())
                .stream()
                .collect(Collectors.groupingBy(s -> s.getPerfil().getId(),
                        Collectors.mapping(ServicoResposta::de, Collectors.toList())));
        return encontrados.stream()
                .map(p -> PrestadorPublicoResposta.de(p, porPerfil.getOrDefault(p.getId(), List.of()), false))
                .toList();
    }

    @Transactional(readOnly = true)
    public PrestadorPublicoResposta obter(Long id) {
        PerfilPrestador perfil = perfis.findOne(filtro(id, null, null, null)).orElseThrow(() ->
                new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Prestador não encontrado"));
        List<ServicoResposta> lista = servicos.findByPerfilIdAndAtivoTrueOrderByNomeAsc(perfil.getId())
                .stream().map(ServicoResposta::de).toList();
        return PrestadorPublicoResposta.de(perfil, lista, true);
    }

    /**
     * A cidade filtra pelo perfil (cidade-base) OU pelo texto "região atendida", já que o
     * prestador pode atender várias cidades e o modelo guarda uma só cidade-base.
     */
    private Specification<PerfilPrestador> filtro(Long id, Long categoriaId, Long cidadeId, String nomeCidade) {
        return (root, query, cb) -> {
            root.fetch("usuario");
            root.fetch("categoria");
            root.fetch("cidade");
            List<Predicate> condicoes = new ArrayList<>();
            condicoes.add(root.get("status").in(statusVisiveis));
            condicoes.add(cb.isTrue(root.get("usuario").get("ativo")));
            if (id != null) {
                condicoes.add(cb.equal(root.get("id"), id));
            }
            if (categoriaId != null) {
                condicoes.add(cb.equal(root.get("categoria").get("id"), categoriaId));
            }
            if (cidadeId != null) {
                String trecho = "%" + nomeCidade.toLowerCase(Locale.ROOT) + "%";
                condicoes.add(cb.or(
                        cb.equal(root.get("cidade").get("id"), cidadeId),
                        cb.like(cb.lower(root.get("regiaoAtendida")), trecho)));
            }
            return cb.and(condicoes.toArray(new Predicate[0]));
        };
    }
}
