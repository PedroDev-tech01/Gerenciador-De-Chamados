package umc.devapp.gerenciadorChamados.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;
import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.entity.Cliente;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@ActiveProfiles("test")
@DisplayName("ClienteRepository (banco embutido)")
class ClienteRepositoryTest {

    @Autowired
    private ClienteRepository clientes;

    private Cliente maria;

    @BeforeEach
    void preparar() {
        clientes.deleteAll();
        maria = clientes.save(Fixtures.cliente(false));
    }

    @Test
    @DisplayName("positivo: encontra e-mail já cadastrado")
    void emailExistente() {
        // Act
        boolean existe = clientes.existsByEmailEndereco("maria@empresa.com");

        // Assert
        assertThat(existe).isTrue();
    }

    @Test
    @DisplayName("negativo: e-mail não cadastrado")
    void emailInexistente() {
        // Act
        boolean existe = clientes.existsByEmailEndereco("ninguem@empresa.com");

        // Assert
        assertThat(existe).isFalse();
    }

    @Test
    @DisplayName("positivo e negativo: documento de OUTRO cliente (usado na atualização)")
    void documentoDeOutroCliente() {
        // Act
        boolean doProprio = clientes.existsByDocumentoNumeroAndIdNot("52998224725", maria.getId());
        boolean deOutro = clientes.existsByDocumentoNumeroAndIdNot("52998224725", "outro-id");

        // Assert
        assertThat(doProprio).isFalse();
        assertThat(deOutro).isTrue();
    }
}
