package umc.devapp.gerenciadorChamados.repository;

import umc.devapp.gerenciadorChamados.entity.Chamado;
import umc.devapp.gerenciadorChamados.dto.FiltroChamado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import java.util.List;

/**
 * Implementação do fragmento {@link ChamadoConsultaRepository} (o Spring Data encontra pelo sufixo "Impl").
 */
public class ChamadoConsultaRepositoryImpl implements ChamadoConsultaRepository {

    private final MongoTemplate mongo;

    public ChamadoConsultaRepositoryImpl(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public Page<Chamado> buscar(FiltroChamado filtro, Pageable paginacao) {
        Query consulta = new Query();
        adicionarSePresente(consulta, "status", filtro.status());
        adicionarSePresente(consulta, "tipo", filtro.tipo());
        adicionarSePresente(consulta, "prioridade", filtro.prioridade());
        long total = mongo.count(consulta, Chamado.class);
        List<Chamado> pagina = mongo.find(consulta.with(paginacao), Chamado.class);
        return new PageImpl<>(pagina, paginacao, total);
    }

    private static void adicionarSePresente(Query consulta, String campo, Object valor) {
        if (valor == null) {
            return;
        }
        consulta.addCriteria(Criteria.where(campo).is(valor));
    }
}
