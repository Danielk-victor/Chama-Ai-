package br.com.chamaai.documento;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DocumentoRepository extends JpaRepository<DocumentoIdentificacao, Long> {

    Optional<DocumentoIdentificacao> findFirstByPerfilIdOrderByIdDesc(Long perfilId);

    @Query("""
            select d from DocumentoIdentificacao d
            join fetch d.perfil p join fetch p.usuario join fetch p.categoria
            where d.status = :status
            order by d.enviadoEm asc, d.id asc""")
    List<DocumentoIdentificacao> listarPorStatus(@Param("status") StatusDocumento status);

    @Query("""
            select d from DocumentoIdentificacao d
            join fetch d.perfil p join fetch p.usuario join fetch p.categoria
            where d.id = :id""")
    Optional<DocumentoIdentificacao> buscarCompleto(@Param("id") Long id);
}
