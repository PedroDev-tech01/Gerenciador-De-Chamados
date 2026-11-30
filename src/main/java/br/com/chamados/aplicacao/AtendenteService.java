package br.com.chamados.aplicacao;

import br.com.chamados.dominio.atribuicao.CargaAtendente;
import br.com.chamados.dominio.modelo.Atendente;
import br.com.chamados.dominio.modelo.StatusChamado;
import br.com.chamados.dominio.modelo.TipoChamado;
import br.com.chamados.dominio.valor.Email;
import br.com.chamados.infraestrutura.persistencia.AtendenteRepository;
import br.com.chamados.infraestrutura.persistencia.ChamadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AtendenteService {

    private final AtendenteRepository atendentes;
    private final ChamadoRepository chamados;
    private final Clock relogio;

    public AtendenteService(AtendenteRepository atendentes, ChamadoRepository chamados, Clock relogio) {
        this.atendentes = atendentes;
        this.chamados = chamados;
        this.relogio = relogio;
    }

    public Atendente cadastrar(String nome, Email email, String matricula, TipoChamado especialidade) {
        ConflitoException.seVerdadeiro(atendentes.existsByMatricula(matricula),
                "Já existe um atendente com a matrícula " + matricula + ".");
        Atendente atendente = new Atendente(nome, email, matricula, especialidade, LocalDateTime.now(relogio));
        return atendentes.save(atendente);
    }

    public Atendente buscar(String id) {
        return atendentes.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atendente", id));
    }

    public Page<Atendente> listar(Pageable paginacao) {
        return atendentes.findAll(paginacao);
    }

    public void desativar(String id) {
        Atendente atendente = buscar(id);
        atendente.desativar();
        atendentes.save(atendente);
    }

    /**
     * Atendentes ativos com a quantidade de chamados em andamento de cada um.
     */
    public List<CargaAtendente> cargasAtivas() {
        return atendentes.findByAtivoTrue().stream()
                .map(this::cargaDe)
                .toList();
    }

    private CargaAtendente cargaDe(Atendente atendente) {
        long ativos = chamados.countByAtendenteIdAndStatusIn(atendente.getId(), StatusChamado.ativos());
        return new CargaAtendente(atendente, ativos);
    }
}
