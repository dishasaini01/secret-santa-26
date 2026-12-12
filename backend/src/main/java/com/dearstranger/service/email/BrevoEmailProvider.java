package com.dearstranger.service.email;

import com.dearstranger.config.AppProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class BrevoEmailProvider implements EmailProvider {

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    private final AppProperties properties;
    private final RestClient restClient;

    public BrevoEmailProvider(AppProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder().build();
    }

    @Override
    public String name() {
        return "brevo";
    }

    @Override
    public void send(EmailMessage message) {
        String apiKey = properties.getEmail().getBrevoApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Brevo API key (app.email.brevo-api-key) is not configured.");
        }

        SenderParts sender = parseSender(message.from());
        Map<String, Object> payload = Map.of(
                "sender", Map.of("name", sender.name(), "email", sender.email()),
                "to", List.of(Map.of("email", message.to())),
                "subject", message.subject(),
                "htmlContent", message.htmlBody(),
                "textContent", message.textBody()
        );

        restClient.post()
                .uri(BREVO_API_URL)
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }

    private SenderParts parseSender(String from) {
        int open = from.indexOf('<');
        int close = from.indexOf('>');
        if (open > 0 && close > open) {
            return new SenderParts(from.substring(0, open).trim(), from.substring(open + 1, close).trim());
        }
        return new SenderParts("Dear Stranger", from.trim());
    }

    private record SenderParts(String name, String email) {
    }
}
