package com.dearstranger.service.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Local development / dry-run email provider that avoids external API calls
 * and masks recipient email addresses in logs.
 */
@Component
public class ConsoleEmailProvider implements EmailProvider {

    private static final Logger log = LoggerFactory.getLogger(ConsoleEmailProvider.class);
    private final List<EmailMessage> sentMessages = new CopyOnWriteArrayList<>();

    @Override
    public String name() {
        return "console";
    }

    @Override
    public void send(EmailMessage message) {
        sentMessages.add(message);
        log.info("[ConsoleEmailProvider] Simulated email delivery to {} | subject='{}'",
                maskEmail(message.to()), message.subject());
    }

    public List<EmailMessage> getSentMessages() {
        return List.copyOf(sentMessages);
    }

    public void clear() {
        sentMessages.clear();
    }

    private String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(at);
    }
}
