package br.com.chamaai.prestador;

import br.com.chamaai.compartilhado.RegraDeNegocioException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras de serviços e valores do prestador (US07 / RF04). */
@Service
public class ServicoService {

    private final PerfilPrestadorRepository perfis;
    private final ServicoRepository servicos;

    public ServicoService(PerfilPrestadorRepository perfis, ServicoRepository servicos) {
        this.perfis = perfis;
        this.servicos = servicos;
    }

    @Transactional(readOnly = true)
    public List<ServicoResposta> listar(Long usuarioId) {
        PerfilPrestador perfil = perfilDoUsuario(usuarioId);
        return servicos.findByPerfilIdAndAtivoTrueOrderByNomeAsc(perfil.getId())
                .stream().map(ServicoResposta::de).toList();
    }

    @Transactional
    public ServicoResposta criar(Long usuarioId, ServicoRequisicao req) {
        PerfilPrestador perfil = perfilDoUsuario(usuarioId);
        Servico servico = new Servico();
        servico.setPerfil(perfil);
        preencher(servico, req);
        return ServicoResposta.de(servicos.save(servico));
    }

    @Transactional
    public ServicoResposta atualizar(Long usuarioId, Long servicoId, ServicoRequisicao req) {
        Servico servico = servicoDoUsuario(usuarioId, servicoId);
        preencher(servico, req);
        return ServicoResposta.de(servicos.save(servico));
    }

    /** Exclusão lógica: o serviço some da lista, mas o registro continua no banco. */
    @Transactional
    public void remover(Long usuarioId, Long servicoId) {
        Servico servico = servicoDoUsuario(usuarioId, servicoId);
        servico.setAtivo(false);
        servicos.save(servico);
    }

    /** Aplica a regra do valor: obrigatório e positivo, exceto em A_COMBINAR (onde fica nulo). */
    private void preencher(Servico servico, ServicoRequisicao req) {
        BigDecimal valor = req.valor();
        if (req.tipoCobranca() == TipoCobranca.A_COMBINAR) {
            valor = null;
        } else if (valor == null || valor.signum() <= 0) {
            throw new RegraDeNegocioException(HttpStatus.BAD_REQUEST,
                    "Informe um valor maior que zero ou escolha 'a combinar'");
        }
        servico.setNome(req.nome().trim());
        servico.setTipoCobranca(req.tipoCobranca());
        servico.setValor(valor);
    }

    private PerfilPrestador perfilDoUsuario(Long usuarioId) {
        return perfis.findByUsuarioId(usuarioId).orElseThrow(() -> new RegraDeNegocioException(
                HttpStatus.BAD_REQUEST, "Crie seu perfil antes de cadastrar serviços"));
    }

    private Servico servicoDoUsuario(Long usuarioId, Long servicoId) {
        PerfilPrestador perfil = perfilDoUsuario(usuarioId);
        return servicos.findByIdAndPerfilIdAndAtivoTrue(servicoId, perfil.getId()).orElseThrow(() ->
                new RegraDeNegocioException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));
    }
}
