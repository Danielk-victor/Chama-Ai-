package br.com.chamaai.prestador;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findByPerfilIdAndAtivoTrueOrderByNomeAsc(Long perfilId);

    List<Servico> findByPerfilIdInAndAtivoTrueOrderByNomeAsc(Collection<Long> perfilIds);

    Optional<Servico> findByIdAndPerfilIdAndAtivoTrue(Long id, Long perfilId);
}
