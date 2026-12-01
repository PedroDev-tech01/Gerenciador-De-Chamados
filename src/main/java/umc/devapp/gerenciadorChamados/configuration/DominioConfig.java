package umc.devapp.gerenciadorChamados.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import umc.devapp.gerenciadorChamados.command.AcaoChamadoFactory;
import umc.devapp.gerenciadorChamados.decorator.PrazoSla;
import umc.devapp.gerenciadorChamados.decorator.PrazoSlaFactory;
import umc.devapp.gerenciadorChamados.notificacao.EmailService;
import umc.devapp.gerenciadorChamados.notificacao.NotificadorDeChamado;
import umc.devapp.gerenciadorChamados.notificacao.ServicoNotificacaoFactory;
import umc.devapp.gerenciadorChamados.notificacao.SmsService;
import umc.devapp.gerenciadorChamados.notificacao.WhatsAppService;
import umc.devapp.gerenciadorChamados.strategy.AtribuicaoPorMenorCarga;
import umc.devapp.gerenciadorChamados.strategy.EstrategiaAtribuicao;

import java.time.Clock;
import java.util.List;
import java.time.ZoneId;

/**
 * Liga as classes dos padrões (Java puro, sem anotações do Spring) ao contêiner.
 * A pilha de decorators é montada por {@link PrazoSlaFactory} com {@code new}, sem recursos do framework.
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
    public EstrategiaAtribuicao estrategiaAtribuicao() {
        return new AtribuicaoPorMenorCarga();
    }

    @Bean
    public AcaoChamadoFactory acaoChamadoFactory() {
        return new AcaoChamadoFactory();
    }

    @Bean
    public ServicoNotificacaoFactory servicoNotificacaoFactory() {
        return new ServicoNotificacaoFactory(List.of(new EmailService(), new WhatsAppService(), new SmsService()));  // Padrão DIP: as implementações são ligadas aqui
    }

    @Bean
    public NotificadorDeChamado notificadorDeChamado(ServicoNotificacaoFactory fabrica, Clock relogio) {
        return new NotificadorDeChamado(fabrica, relogio);
    }
}
