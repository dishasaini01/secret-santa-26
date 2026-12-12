package com.dearstranger.controller;

import com.dearstranger.config.AppProperties;
import com.dearstranger.dto.MatchingSummaryResponse;
import com.dearstranger.dto.TestEmailRequest;
import com.dearstranger.service.DataRetentionService;
import com.dearstranger.service.EmailDeliveryService;
import com.dearstranger.service.MatchingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

/**
 * Protected operational endpoints for pre-Christmas email testing, matching verification,
 * and scheduled purge checks. Disabled unless {@code app.admin.api-key} is configured.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AppProperties properties;
    private final MatchingService matchingService;
    private final EmailDeliveryService emailDeliveryService;
    private final DataRetentionService dataRetentionService;

    public AdminController(
            AppProperties properties,
            MatchingService matchingService,
            EmailDeliveryService emailDeliveryService,
            DataRetentionService dataRetentionService
    ) {
        this.properties = properties;
        this.matchingService = matchingService;
        this.emailDeliveryService = emailDeliveryService;
        this.dataRetentionService = dataRetentionService;
    }

    @PostMapping("/run-matching")
    public MatchingSummaryResponse runMatching(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey,
            @RequestParam(defaultValue = "false") boolean force
    ) {
        requireAdmin(adminKey);
        return matchingService.runMatching(force);
    }

    @PostMapping("/deliver-pending")
    public EmailDeliveryService.DeliveryBatchResult deliverPending(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey,
            @RequestParam(defaultValue = "false") boolean force
    ) {
        requireAdmin(adminKey);
        return emailDeliveryService.deliverPendingLetters(force);
    }

    @PostMapping("/send-test-email")
    public Map<String, String> sendTestEmail(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey,
            @Valid @RequestBody TestEmailRequest request
    ) {
        requireAdmin(adminKey);
        emailDeliveryService.sendTestEmail(request.recipientEmail());
        return Map.of("status", "sent");
    }

    @PostMapping("/purge-expired")
    public DataRetentionService.PurgeResult purgeExpired(
            @RequestHeader(value = "X-Admin-Key", required = false) String adminKey,
            @RequestParam(defaultValue = "false") boolean force
    ) {
        requireAdmin(adminKey);
        return dataRetentionService.purgeExpiredData(force);
    }

    private void requireAdmin(String providedKey) {
        String configuredKey = properties.getAdmin().getApiKey();
        if (configuredKey == null || configuredKey.isBlank() || providedKey == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access is disabled or unauthorized.");
        }
        boolean matches = MessageDigest.isEqual(
                configuredKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8)
        );
        if (!matches) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid admin key.");
        }
    }
}
