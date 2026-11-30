package br.com.chamados.infraestrutura.persistencia;

import br.com.chamados.dominio.modelo.Atendente;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AtendenteRepository extends MongoRepository<Atendente, String> {

    List<Atendente> findByAtivoTrue();

    boolean existsByMatricula(String matricula);
}
