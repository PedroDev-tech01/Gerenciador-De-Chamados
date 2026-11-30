package br.com.chamados.infraestrutura.persistencia;

import br.com.chamados.dominio.modelo.Avaliacao;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

/**
 * Relacionamento Chamado 1:1 Avaliacao.
 */
public interface AvaliacaoRepository extends MongoRepository<Avaliacao, String> {

    Optional<Avaliacao> findByChamadoId(String chamadoId);

    boolean existsByChamadoId(String chamadoId);
}
