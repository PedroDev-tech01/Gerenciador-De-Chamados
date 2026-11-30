package umc.devapp.gerenciadorChamados.repository;

import umc.devapp.gerenciadorChamados.entity.Cliente;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ClienteRepository extends MongoRepository<Cliente, String> {

    boolean existsByEmailEndereco(String email);

    boolean existsByDocumentoNumero(String documento);

    boolean existsByEmailEnderecoAndIdNot(String email, String id);

    boolean existsByDocumentoNumeroAndIdNot(String documento, String id);
}
