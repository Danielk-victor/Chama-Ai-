package br.com.chamaai.prestador;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PerfilPrestadorRepository
        extends JpaRepository<PerfilPrestador, Long>, JpaSpecificationExecutor<PerfilPrestador> {

    Optional<PerfilPrestador> findByUsuarioId(Long usuarioId);
}
