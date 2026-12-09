package br.com.chamaai.agendamento;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DisponibilidadeRepository extends JpaRepository<Disponibilidade, Long> {

    List<Disponibilidade> findByPerfilIdOrderByDiaSemanaAscHoraInicioAsc(Long perfilId);

    List<Disponibilidade> findByPerfilIdAndDiaSemanaOrderByHoraInicioAsc(Long perfilId, short diaSemana);

    @Modifying(clearAutomatically = true)
    @Query("delete from Disponibilidade d where d.perfil.id = :perfilId")
    void apagarDoPerfil(@Param("perfilId") Long perfilId);
}
