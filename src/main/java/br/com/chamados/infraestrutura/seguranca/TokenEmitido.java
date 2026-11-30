package br.com.chamados.infraestrutura.seguranca;

public record TokenEmitido(String token, long expiraEmSegundos) {
}
