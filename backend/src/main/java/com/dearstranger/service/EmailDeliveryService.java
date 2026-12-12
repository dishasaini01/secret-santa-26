package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import com.dearstranger.domain.DeliveryStatus;
import com.dearstranger.domain.LetterAssignment;
import com.dearstranger.domain.LetterSubmission;
import com.dearstranger.repository.LetterAssignmentRepository;
import com.dearstranger.service.email.EmailProvider;
import com.dearstranger.service.email.EmailProvider.EmailMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EmailDeliveryService {

    private static final Logger log = LoggerFactory.getLogger(EmailDeliveryService.class);

    private final LetterAssignmentRepository assignmentRepository;
    private final EmailTemplateService templateService;
    private final Map<String, EmailProvider> providersByName;
    private final AppProperties properties;
    private final Clock clock;

    public EmailDeliveryService(
            LetterAssignmentRepository assignmentRepository,
            EmailTemplateService templateService,
            List<EmailProvider> providers,
            AppProperties properties,
            Clock clock
    ) {
        this.assignmentRepository = assignmentRepository;
        this.templateService = templateService;
        this.providersByName = providers.stream()
                .collect(Collectors.toMap(p -> p.name().toLowerCase(), Function.identity()));
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public DeliveryBatchResult deliverPendingLetters(boolean forceBeforeSendAt) {
        Instant now = clock.instant();
        if (!forceBeforeSendAt && now.isBefore(properties.getDelivery().getSendAt())) {
            return new DeliveryBatchResult(0, 0, 0);
        }

        List<LetterAssignment> batch = assignmentRepository
                .findByDeliveryStatusInAndRetryCountLessThanOrderByAssignedAtAsc(
                        List.of(DeliveryStatus.PENDING, DeliveryStatus.FAILED),
                        properties.getDelivery().getMaxRetries(),
                        PageRequest.of(0, properties.getDelivery().getBatchSize())
                );

        if (batch.isEmpty()) {
            return new DeliveryBatchResult(0, 0, 0);
        }

        EmailProvider provider = resolveProvider();
        int sent = 0;
        int failed = 0;

        for (LetterAssignment assignment : batch) {
            LetterSubmission recipient = assignment.getRecipientSubmission();
            try {
                String html = templateService.renderHtml(
                        assignment.getDeliveredContent(),
                        recipient.getNoteToSelf(),
                        assignment.getDeliveryToken()
                );
                String text = templateService.renderPlainText(
                        assignment.getDeliveredContent(),
                        recipient.getNoteToSelf(),
                        assignment.getDeliveryToken()
                );
                provider.send(new EmailMessage(
                        properties.getEmail().getFromAddress(),
                        recipient.getEmail(),
                        EmailTemplateService.CHRISTMAS_SUBJECT,
                        html,
                        text
                ));
                assignment.markSent(clock.instant());
                sent++;
            } catch (Exception ex) {
                assignment.markFailed(ex.getMessage());
                failed++;
                log.warn("Failed to deliver assignment {} via {}: {}",
                        assignment.getId(), provider.name(), ex.getMessage());
            }
        }

        assignmentRepository.saveAll(batch);
        log.info("Delivery batch processed via {}: attempted={}, sent={}, failed={}",
                provider.name(), batch.size(), sent, failed);
        return new DeliveryBatchResult(batch.size(), sent, failed);
    }

    public void sendTestEmail(String recipientEmail) {
        EmailProvider provider = resolveProvider();
        String sampleLetter = """
                Dear stranger,

                This is a pre-Christmas test delivery from dear stranger. If you can read this cleanly in your inbox, your email provider and stationery link are ready for December 25.

                Wishing you a calm, warm holiday season ahead.""";
        String html = templateService.renderHtml(
                sampleLetter,
                "Remember to rest and enjoy the quiet moments this winter.",
                "preview-test-token"
        );
        String text = templateService.renderPlainText(
                sampleLetter,
                "Remember to rest and enjoy the quiet moments this winter.",
                "preview-test-token"
        );

        provider.send(new EmailMessage(
                properties.getEmail().getFromAddress(),
                recipientEmail,
                "[Test] " + EmailTemplateService.CHRISTMAS_SUBJECT,
                html,
                text
        ));
    }

    private EmailProvider resolveProvider() {
        String configured = properties.getEmail().getProvider().toLowerCase();
        EmailProvider provider = providersByName.get(configured);
        if (provider == null) {
            throw new IllegalStateException("Unsupported email provider configured: " + configured);
        }
        return provider;
    }

    public record DeliveryBatchResult(int attempted, int sent, int failed) {
    }
}
