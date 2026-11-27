package br.com.chamaai.prestador;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilPrestadorRepository extends JpaRepository<PerfilPrestador, Long> {

    Optional<PerfilPrestador> findByUsuarioId(Long usuarioId);
}
