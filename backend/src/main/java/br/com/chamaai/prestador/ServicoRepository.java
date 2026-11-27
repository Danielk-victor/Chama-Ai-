package br.com.chamaai.prestador;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findByPerfilIdAndAtivoTrueOrderByNomeAsc(Long perfilId);

    /** Garante que o serviço pertence ao perfil do usuário logado (ninguém mexe no serviço de outro). */
    Optional<Servico> findByIdAndPerfilIdAndAtivoTrue(Long id, Long perfilId);
}
