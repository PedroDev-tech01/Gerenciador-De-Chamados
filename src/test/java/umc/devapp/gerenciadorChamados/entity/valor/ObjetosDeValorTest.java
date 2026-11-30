package umc.devapp.gerenciadorChamados.entity.valor;

import umc.devapp.gerenciadorChamados.Fixtures;
import umc.devapp.gerenciadorChamados.exception.RegraNegocioException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Objetos de valor (primitivos encapsulados)")
class ObjetosDeValorTest {

    @Test
    @DisplayName("e-mail é normalizado e validado")
    void email() {
        // Act + Assert
        assertEquals("maria@empresa.com", new Email("  Maria@Empresa.COM ").endereco());
        assertThrows(RegraNegocioException.class, () -> new Email("maria.empresa.com"));
        assertThrows(RegraNegocioException.class, () -> new Email(null));
    }

    @Test
    @DisplayName("telefone guarda só os dígitos e exige DDD")
    void telefone() {
        // Act + Assert
        assertEquals("11987654321", new Telefone("(11) 98765-4321").numero());
        assertThrows(RegraNegocioException.class, () -> new Telefone("98765-4321"));
    }

    @Test
    @DisplayName("CPF válido é aceito e CPF com dígito errado é recusado")
    void cpf() {
        // Arrange
        Documento cpf = new Documento("529.982.247-25");

        // Act + Assert
        assertEquals("52998224725", cpf.numero());
        assertFalse(cpf.pessoaJuridica());
        assertThrows(RegraNegocioException.class, () -> new Documento("529.982.247-24"));
        assertThrows(RegraNegocioException.class, () -> new Documento("111.111.111-11"));
    }

    @Test
    @DisplayName("CNPJ válido é aceito e CNPJ com dígito errado é recusado")
    void cnpj() {
        // Arrange
        Documento cnpj = new Documento("11.222.333/0001-81");

        // Act + Assert
        assertTrue(cnpj.pessoaJuridica());
        assertThrows(RegraNegocioException.class, () -> new Documento("11.222.333/0001-80"));
    }

    @Test
    @DisplayName("protocolo segue o formato CHaaaammdd-XXXXXX")
    void protocolo() {
        // Arrange
        Protocolo protocolo = Protocolo.gerar(Fixtures.QUARTA);

        // Act + Assert
        assertTrue(protocolo.valor().matches("CH20261125-[A-Z0-9]{6}"));
        assertThrows(RegraNegocioException.class, () -> new Protocolo("123"));
    }

    @Test
    @DisplayName("nota vai de 1 a 5 e é satisfatória a partir de 4")
    void nota() {
        // Act + Assert
        assertTrue(new Nota(4).satisfatoria());
        assertFalse(new Nota(3).satisfatoria());
        assertThrows(RegraNegocioException.class, () -> new Nota(0));
        assertThrows(RegraNegocioException.class, () -> new Nota(6));
    }
}
