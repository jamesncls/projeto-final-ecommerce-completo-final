package com.example.authservice.infrastructure.mail;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.example.authservice.application.port.MailSender;

@Component
@Profile({"dev", "local", "test", "postgres"})
public class LogMailSender implements MailSender {
    private static final Logger log = LoggerFactory.getLogger(LogMailSender.class);

    @Override
    public void sendMagicLink(String toEmail, String magicUrl, Instant expiresAt) {
        log.info("[DEV] Magic Link para {}: {} (expira em {})", toEmail, magicUrl, expiresAt);
    }
}
