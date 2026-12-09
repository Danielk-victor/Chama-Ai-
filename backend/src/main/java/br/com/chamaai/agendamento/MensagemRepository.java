package br.com.chamaai.agendamento;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {

    @Query("""
            select m from Mensagem m join fetch m.remetente
            where m.agendamento.id = :agendamentoId and m.id > :depois
            order by m.id asc""")
    List<Mensagem> listar(@Param("agendamentoId") Long agendamentoId, @Param("depois") Long depois, Pageable pagina);
}
