package umc.devapp.gerenciadorChamados.entity.valor;

import java.util.Arrays;
import java.util.stream.IntStream;

import static umc.devapp.gerenciadorChamados.exception.RegraNegocioException.exigir;

/**
 * CPF (11 dígitos) ou CNPJ (14 dígitos) com validação dos dígitos verificadores.
 */
public record Documento(String numero) {

    private static final int TAMANHO_CPF = 11;
    private static final int TAMANHO_CNPJ = 14;
    private static final int[] PESOS_CNPJ = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    public Documento {
        String digitos = numero == null ? "" : numero.replaceAll("\\D", "");
        exigir(digitos.length() == TAMANHO_CPF || digitos.length() == TAMANHO_CNPJ, "Documento deve ser um CPF ou CNPJ.");
        exigir(!digitos.chars().allMatch(c -> c == digitos.charAt(0)), "Documento inválido.");
        exigir(digitosVerificadoresCorretos(digitos), "Documento inválido: dígitos verificadores não conferem.");
        numero = digitos;
    }

    public boolean pessoaJuridica() {
        return numero.length() == TAMANHO_CNPJ;
    }

    private static boolean digitosVerificadoresCorretos(String digitos) {
        int tamanhoBase = digitos.length() - 2;
        String calculado = digitos.substring(0, tamanhoBase);
        calculado = calculado + digitoVerificador(calculado);
        calculado = calculado + digitoVerificador(calculado);
        return calculado.equals(digitos);
    }

    private static int digitoVerificador(String base) {
        int[] pesos = pesosPara(base);
        int soma = IntStream.range(0, base.length())
                .map(posicao -> Character.getNumericValue(base.charAt(posicao)) * pesos[posicao])
                .sum();
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private static int[] pesosPara(String base) {
        boolean cpf = base.length() < TAMANHO_CPF;
        if (cpf) {
            return IntStream.iterate(base.length() + 1, peso -> peso - 1).limit(base.length()).toArray();
        }
        int inicio = PESOS_CNPJ.length - base.length();
        return Arrays.copyOfRange(PESOS_CNPJ, inicio, PESOS_CNPJ.length);
    }

    @Override
    public String toString() {
        return numero;
    }
}
