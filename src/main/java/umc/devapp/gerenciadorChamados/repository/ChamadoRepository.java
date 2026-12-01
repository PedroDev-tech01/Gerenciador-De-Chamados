package umc.devapp.gerenciadorChamados.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;

import java.time.LocalDateTime;
import java.util.Collection;

/**
 * Acesso aos dados dos chamados (papel do DAO, aqui implementado pelo Spring Data).
 */
public interface ChamadoRepository extends MongoRepository<Chamado, String>, ChamadoConsultaRepository {  // Banco MongoDB: repositório dos chamados

    /** Relacionamento Cliente 1:N Chamado. */
    @Query("{ 'cliente': ?0 }")
    Page<Chamado> buscarPorCliente(String clienteId, Pageable paginacao);

    /** Relacionamento Atendente 1:N Chamado. */
    @Query("{ 'atendente': ?0 }")
    Page<Chamado> buscarPorAtendente(String atendenteId, Pageable paginacao);

    @Query(value = "{ 'atendente': ?0, 'status': { $in: ?1 } }", count = true)
    long contarPorAtendenteEStatus(String atendenteId, Collection<String> status);

    long countByStatus(StatusChamado status);

    long countByStatusInAndPrazoAtendimentoBefore(Collection<StatusChamado> status, LocalDateTime momento);
}
