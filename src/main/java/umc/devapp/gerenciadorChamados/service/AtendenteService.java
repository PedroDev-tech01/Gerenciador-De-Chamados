package umc.devapp.gerenciadorChamados.service;

import umc.devapp.gerenciadorChamados.exception.ConflitoException;
import umc.devapp.gerenciadorChamados.exception.RecursoNaoEncontradoException;
import umc.devapp.gerenciadorChamados.strategy.CargaAtendente;
import umc.devapp.gerenciadorChamados.entity.Atendente;
import umc.devapp.gerenciadorChamados.entity.StatusChamado;
import umc.devapp.gerenciadorChamados.entity.TipoChamado;
import umc.devapp.gerenciadorChamados.entity.valor.Email;
import umc.devapp.gerenciadorChamados.repository.AtendenteRepository;
import umc.devapp.gerenciadorChamados.repository.ChamadoRepository;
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
        ConflitoException.seVerdadeiro(atendentes.existsByEmailEndereco(email.endereco()),
                "Já existe um atendente com o e-mail " + email + ".");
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
        List<String> statusAtivos = StatusChamado.ativos().stream().map(Enum::name).toList();
        long ativos = chamados.contarPorAtendenteEStatus(atendente.getId(), statusAtivos);
        return new CargaAtendente(atendente, ativos);
    }
}
