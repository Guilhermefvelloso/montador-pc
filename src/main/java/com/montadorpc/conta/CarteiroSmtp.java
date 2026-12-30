package com.montadorpc.conta;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.UnsupportedEncodingException;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** No computador, entrega ao Mailpit do docker-compose.yml. No site publicado, ao Gmail. */
@Component
class CarteiroSmtp implements Carteiro {

    private static final Logger LOG = LoggerFactory.getLogger(CarteiroSmtp.class);
    private static final String NOME = "Montador de PC";

    private final JavaMailSenderImpl correio;
    private final String remetente;
    private final boolean disponivel;

    CarteiroSmtp(JavaMailSenderImpl correio, @Value("${montador.email.remetente}") String remetente,
                 @Value("${montador.email.exige-login}") boolean exigeLogin,
                 @Value("${montador.codigo-segredo}") String segredo) {
        this.correio = correio;
        this.remetente = remetente;
        // o Google mostra a senha de app em grupos de 4 letras, e é assim que ela costuma ser colada
        correio.setPassword(StringUtils.trimAllWhitespace(
                correio.getPassword() == null ? "" : correio.getPassword()));
        boolean temLogin = StringUtils.hasText(correio.getUsername()) && StringUtils.hasText(correio.getPassword());
        this.disponivel = StringUtils.hasText(segredo) && (temLogin || !exigeLogin);
        if (!disponivel) {
            LOG.error("Sem EMAIL_USUARIO, EMAIL_SENHA ou CODIGO_SEGREDO: criar conta e recuperar senha ficam fora do ar.");
        }
    }

    @Override
    public boolean disponivel() {
        return disponivel;
    }

    @Override
    public void entregar(Carta carta) {
        if (!disponivel) {
            throw new SemCorreioException("O envio de e-mails está indisponível no momento. "
                    + "O resto do site continua funcionando.");
        }
        try {
            MimeMessage mensagem = correio.createMimeMessage();
            MimeMessageHelper partes = new MimeMessageHelper(mensagem,
                    MimeMessageHelper.MULTIPART_MODE_RELATED, UTF_8.name());
            partes.setFrom(remetente, NOME);
            partes.setTo(carta.para());
            partes.setSubject(carta.assunto());
            partes.setText(carta.texto(), carta.html());
            correio.send(mensagem);
        } catch (MailException | MessagingException | UnsupportedEncodingException e) {
            // a mensagem do erro costuma trazer o e-mail da pessoa: só o tipo vai para o registro
            LOG.error("O e-mail não saiu: {}", motivo(e));
            throw new SemCorreioException("Não deu para mandar o e-mail agora. Tente de novo em alguns minutos.");
        }
    }

    private static String motivo(Throwable erro) {
        StringBuilder tipos = new StringBuilder(erro.getClass().getSimpleName());
        for (Throwable causa = erro.getCause(); causa != null; causa = causa.getCause()) {
            tipos.append(" < ").append(causa.getClass().getSimpleName());
        }
        return tipos.toString();
    }
}
