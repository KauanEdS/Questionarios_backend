package br.ifmg.questionarios.service;

import br.ifmg.questionarios.entity.TokenAcesso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Service
public class EmailQuestionarioService {

    private static final Logger logger = LoggerFactory.getLogger(EmailQuestionarioService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.username:}")
    private String from;

    public EmailQuestionarioService(ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSenderProvider = mailSenderProvider;
    }

    public void enviarLink(TokenAcesso tokenAcesso, String link) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || !StringUtils.hasText(mailHost) || !StringUtils.hasText(from)) {
            registrarLinkNoLog(tokenAcesso, link);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(tokenAcesso.getAluno().getEmail());
            message.setSubject("Questionario: " + tokenAcesso.getQuestionario().getTitulo());
            message.setText("""
                    Ola, %s.

                    Voce recebeu um questionario online.
                    Link: %s
                    Token: %s
                    Valido ate: %s
                    """.formatted(
                    tokenAcesso.getAluno().getNome(),
                    link,
                    tokenAcesso.getToken(),
                    tokenAcesso.getDataExpiracao()
            ));
            mailSender.send(message);
        } catch (MailException ex) {
            logger.warn("Falha ao enviar email real. Link registrado para teste. Motivo: {}", ex.getMessage());
            registrarLinkNoLog(tokenAcesso, link);
        }
    }

    public void enviarRecuperacaoSenha(String email, String link, String token, Instant expiration) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || !StringUtils.hasText(mailHost) || !StringUtils.hasText(from)) {
            registrarRecuperacaoSenhaNoLog(email, link, token, expiration);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(email);
            message.setSubject("Recuperacao de senha");
            message.setText("""
                    Ola.

                    Acesse o link para definir uma nova senha:
                    %s

                    Token: %s
                    Valido ate: %s
                    """.formatted(link, token, expiration));
            mailSender.send(message);
        } catch (MailException ex) {
            logger.warn("Falha ao enviar email de recuperacao. Link registrado para teste. Motivo: {}", ex.getMessage());
            registrarRecuperacaoSenhaNoLog(email, link, token, expiration);
        }
    }

    private void registrarLinkNoLog(TokenAcesso tokenAcesso, String link) {
        logger.info("Link de questionario gerado para {} <{}>: {} | token={} | validade={}",
                tokenAcesso.getAluno().getNome(),
                tokenAcesso.getAluno().getEmail(),
                link,
                tokenAcesso.getToken(),
                tokenAcesso.getDataExpiracao());
    }

    private void registrarRecuperacaoSenhaNoLog(String email, String link, String token, Instant expiration) {
        logger.info("Link de recuperacao de senha gerado para {}: {} | token={} | validade={}",
                email,
                link,
                token,
                expiration);
    }
}
