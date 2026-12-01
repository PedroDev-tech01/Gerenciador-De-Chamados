package umc.devapp.gerenciadorChamados.repository;

import umc.devapp.gerenciadorChamados.entity.Atendente;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AtendenteRepository extends MongoRepository<Atendente, String> {

    List<Atendente> findByAtivoTrue();

    boolean existsByMatricula(String matricula);

    boolean existsByEmailEndereco(String email);
}
