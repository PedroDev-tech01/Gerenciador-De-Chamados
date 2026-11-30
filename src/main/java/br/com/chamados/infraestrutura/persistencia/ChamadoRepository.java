package br.com.chamados.infraestrutura.persistencia;

import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.StatusChamado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.Collection;

public interface ChamadoRepository extends MongoRepository<Chamado, String>, ChamadoConsultaRepository {

    /** Relacionamento Cliente 1:n Chamado. */
    Page<Chamado> findByClienteId(String clienteId, Pageable paginacao);

    /** Relacionamento Atendente 1:n Chamado. */
    Page<Chamado> findByAtendenteId(String atendenteId, Pageable paginacao);

    long countByAtendenteIdAndStatusIn(String atendenteId, Collection<StatusChamado> status);

    long countByStatus(StatusChamado status);

    long countByStatusInAndPrazoAtendimentoBefore(Collection<StatusChamado> status, LocalDateTime momento);
}
