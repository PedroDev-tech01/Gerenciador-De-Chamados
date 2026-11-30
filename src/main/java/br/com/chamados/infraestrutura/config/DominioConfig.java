package br.com.chamados.infraestrutura.config;

import br.com.chamados.dominio.atribuicao.AtribuicaoPorMenorCarga;
import br.com.chamados.dominio.atribuicao.EstrategiaAtribuicao;
import br.com.chamados.dominio.modelo.ChamadoFactory;
import br.com.chamados.dominio.sla.PrazoSla;
import br.com.chamados.dominio.sla.PrazoSlaFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Liga as classes de domínio (Java puro) ao contêiner do Spring.
 * A pilha de decorators é montada por {@link PrazoSlaFactory}, sem recursos do framework.
 */
@Configuration
public class DominioConfig {

    @Bean
    public Clock relogio(@Value("${app.fuso-horario:America/Sao_Paulo}") String fusoHorario) {
        return Clock.system(ZoneId.of(fusoHorario));
    }

    @Bean
    public PrazoSla prazoSla() {
        return PrazoSlaFactory.padrao();
    }

    @Bean
    public ChamadoFactory chamadoFactory(PrazoSla prazoSla, Clock relogio) {
        return new ChamadoFactory(prazoSla, relogio);
    }

    @Bean
    public EstrategiaAtribuicao estrategiaAtribuicao() {
        return new AtribuicaoPorMenorCarga();
    }
}
