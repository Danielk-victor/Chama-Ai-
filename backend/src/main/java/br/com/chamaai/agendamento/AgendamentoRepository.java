package br.com.chamaai.agendamento;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    @Query("""
            select a from Agendamento a
            join fetch a.perfil p join fetch p.usuario
            join fetch a.contratante join fetch a.servico
            where a.contratante.id = :usuarioId or p.usuario.id = :usuarioId
            order by a.data desc, a.horaInicio desc""")
    List<Agendamento> listarDoUsuario(@Param("usuarioId") Long usuarioId);

    @Query("""
            select a from Agendamento a
            join fetch a.perfil p join fetch p.usuario
            join fetch a.contratante join fetch a.servico
            where a.id = :id""")
    Optional<Agendamento> buscarCompleto(@Param("id") Long id);

    @Query("""
            select count(a) > 0 from Agendamento a
            where a.perfil.id = :perfilId and a.data = :data and a.status = :status
              and a.horaInicio < :fim and a.horaFim > :inicio and a.id <> :ignorarId""")
    boolean existeSobreposicao(@Param("perfilId") Long perfilId, @Param("data") LocalDate data,
                               @Param("inicio") LocalTime inicio, @Param("fim") LocalTime fim,
                               @Param("status") StatusAgendamento status, @Param("ignorarId") Long ignorarId);

    List<Agendamento> findByPerfilIdAndDataAndStatus(Long perfilId, LocalDate data, StatusAgendamento status);
}
