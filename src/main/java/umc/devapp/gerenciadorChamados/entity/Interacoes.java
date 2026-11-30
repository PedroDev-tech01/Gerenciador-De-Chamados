package umc.devapp.gerenciadorChamados.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Coleção de primeira classe (Calistenia de Objetos): encapsula a lista de interações
 * e é imutável — cada registro devolve uma nova instância.
 */
public final class Interacoes {

    private final List<Interacao> itens;

    public Interacoes(List<Interacao> itens) {
        this.itens = List.copyOf(itens);
    }

    public static Interacoes vazia() {
        return new Interacoes(List.of());
    }

    public Interacoes com(Interacao nova) {
        List<Interacao> copia = new ArrayList<>(itens);
        copia.add(nova);
        return new Interacoes(copia);
    }

    public List<Interacao> listar() {
        return itens;
    }

    public int quantidade() {
        return itens.size();
    }

    public Optional<Interacao> ultima() {
        return itens.stream().reduce((anterior, proxima) -> proxima);
    }
}
