package com.dearstranger.service.email;

import com.dearstranger.config.AppProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class ResendEmailProvider implements EmailProvider {

    private static final String RESEND_API_URL = "https://api.resend.com/emails";

    private final AppProperties properties;
    private final RestClient restClient;

    public ResendEmailProvider(AppProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder().build();
    }

    @Override
    public String name() {
        return "resend";
    }

    @Override
    public void send(EmailMessage message) {
        String apiKey = properties.getEmail().getResendApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Resend API key (app.email.resend-api-key) is not configured.");
        }

        Map<String, Object> payload = Map.of(
                "from", message.from(),
                "to", List.of(message.to()),
                "subject", message.subject(),
                "html", message.htmlBody(),
                "text", message.textBody()
        );

        restClient.post()
                .uri(RESEND_API_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toBodilessEntity();
    }
}
