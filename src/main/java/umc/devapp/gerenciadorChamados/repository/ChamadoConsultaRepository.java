package umc.devapp.gerenciadorChamados.repository;

import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.dto.FiltroChamado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Fragmento de repositório para a consulta com filtros opcionais.
 */
public interface ChamadoConsultaRepository {

    Page<Chamado> buscar(FiltroChamado filtro, Pageable paginacao);
}
