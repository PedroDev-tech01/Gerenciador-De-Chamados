package br.com.chamados.infraestrutura.persistencia;

import br.com.chamados.dominio.modelo.Chamado;
import br.com.chamados.dominio.modelo.FiltroChamado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Fragmento de repositório para a consulta com filtros opcionais.
 */
public interface ChamadoConsultaRepository {

    Page<Chamado> buscar(FiltroChamado filtro, Pageable paginacao);
}
