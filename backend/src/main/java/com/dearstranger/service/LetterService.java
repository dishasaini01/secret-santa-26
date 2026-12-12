package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import com.dearstranger.domain.DeliveryStatus;
import com.dearstranger.domain.LetterAssignment;
import com.dearstranger.domain.LetterStatus;
import com.dearstranger.domain.LetterSubmission;
import com.dearstranger.domain.ReactionType;
import com.dearstranger.dto.ProjectStatsResponse;
import com.dearstranger.dto.ReactionResponse;
import com.dearstranger.dto.ReceiptStatusResponse;
import com.dearstranger.dto.ReceivedLetterResponse;
import com.dearstranger.dto.SubmitLetterRequest;
import com.dearstranger.dto.SubmitLetterResponse;
import com.dearstranger.repository.LetterAssignmentRepository;
import com.dearstranger.repository.LetterSubmissionRepository;
import com.dearstranger.service.exception.DuplicateSubmissionException;
import com.dearstranger.service.exception.InvalidLetterException;
import com.dearstranger.service.exception.ResourceNotFoundException;
import com.dearstranger.service.exception.SubmissionsClosedException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class LetterService {

    static final String CONFIRMATION_MESSAGE =
            "Your letter is going somewhere. A stranger will read your words this Christmas. Now, all you have to do is wait for yours.";

    private static final Pattern STRICT_EMAIL_PATTERN = Pattern.compile(
            "^[a-z0-9._%+-]+@[a-z0-9.-]+\\.[a-z]{2,63}$"
    );

    private final LetterSubmissionRepository submissionRepository;
    private final LetterAssignmentRepository assignmentRepository;
    private final ModerationService moderationService;
    private final AppProperties properties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    public LetterService(
            LetterSubmissionRepository submissionRepository,
            LetterAssignmentRepository assignmentRepository,
            ModerationService moderationService,
            AppProperties properties,
            Clock clock
    ) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.moderationService = moderationService;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public SubmitLetterResponse submitLetter(SubmitLetterRequest request) {
        Instant now = clock.instant();
        if (!now.isBefore(properties.getSubmissions().getCloseAt())) {
            throw new SubmissionsClosedException(
                    "Submissions for this Christmas have closed so we can begin matching letters."
            );
        }

        String normalizedEmail = normalizeAndValidateEmail(request.email());
        String emailHash = hashEmail(normalizedEmail);

        if (submissionRepository.existsByEmailHash(emailHash)) {
            throw new DuplicateSubmissionException(
                    "It looks like you've already tucked a letter into the mailbox with this email. One letter per person keeps the exchange fair."
            );
        }

        ModerationService.ModerationResult letterResult = moderationService.evaluateLetter(request.content());
        if (!letterResult.approved()) {
            throw new InvalidLetterException(letterResult.rejectionReason());
        }

        ModerationService.ModerationResult noteResult = moderationService.evaluateNoteToSelf(request.noteToSelf());
        if (!noteResult.approved()) {
            throw new InvalidLetterException(noteResult.rejectionReason());
        }

        String receiptToken = generateToken();
        LetterSubmission submission = new LetterSubmission(
                normalizedEmail,
                emailHash,
                letterResult.normalizedContent(),
                noteResult.normalizedContent(),
                LetterStatus.APPROVED,
                null,
                receiptToken,
                now
        );

        try {
            submissionRepository.saveAndFlush(submission);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateSubmissionException(
                    "It looks like you've already tucked a letter into the mailbox with this email. One letter per person keeps the exchange fair."
            );
        }

        long waitingCount = submissionRepository.countByStatus(LetterStatus.APPROVED);
        return new SubmitLetterResponse(
                CONFIRMATION_MESSAGE,
                receiptToken,
                properties.getDelivery().getSendAt(),
                properties.getRetention().getDeleteAt(),
                waitingCount
        );
    }

    @Transactional(readOnly = true)
    public ProjectStatsResponse getStats() {
        Instant now = clock.instant();
        return new ProjectStatsResponse(
                submissionRepository.countByStatus(LetterStatus.APPROVED),
                assignmentRepository.countByReactionIsNotNull(),
                now.isBefore(properties.getSubmissions().getCloseAt()),
                properties.getSubmissions().getCloseAt(),
                properties.getDelivery().getSendAt(),
                properties.getRetention().getDeleteAt()
        );
    }

    @Transactional
    public ReceivedLetterResponse readLetter(String deliveryToken) {
        LetterAssignment assignment = assignmentRepository.findByDeliveryToken(deliveryToken)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "We couldn't find that letter. It may have expired after our Christmas retention period."
                ));

        assignment.markOpened(clock.instant());
        return new ReceivedLetterResponse(
                assignment.getDeliveredContent(),
                assignment.getRecipientSubmission().getNoteToSelf(),
                assignment.getSentAt() != null ? assignment.getSentAt() : assignment.getAssignedAt(),
                assignment.getReaction(),
                assignment.getReactedAt()
        );
    }

    @Transactional
    public ReactionResponse reactToLetter(String deliveryToken, ReactionType reaction) {
        LetterAssignment assignment = assignmentRepository.findByDeliveryToken(deliveryToken)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "We couldn't find that letter. It may have expired after our Christmas retention period."
                ));

        Instant now = clock.instant();
        assignment.recordReaction(reaction, now);
        return new ReactionResponse(
                reaction,
                now,
                "Your anonymous warmth has been recorded. The stranger who wrote this will know their words mattered."
        );
    }

    @Transactional(readOnly = true)
    public ReceiptStatusResponse getReceiptStatus(String receiptToken) {
        LetterSubmission submission = submissionRepository.findByReceiptToken(receiptToken)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "We couldn't find a letter receipt for that link."
                ));

        Optional<LetterAssignment> sentAssignment = assignmentRepository.findBySenderSubmissionId(submission.getId());
        if (sentAssignment.isEmpty()) {
            return new ReceiptStatusResponse(
                    false,
                    false,
                    null,
                    "Your letter is safely waiting for December 25 to reach a stranger.",
                    submission.getCreatedAt()
            );
        }

        LetterAssignment assignment = sentAssignment.get();
        boolean delivered = assignment.getDeliveryStatus() == DeliveryStatus.SENT;
        ReactionType reaction = assignment.getReaction();
        boolean hasReaction = reaction != null;

        String statusMessage;
        if (hasReaction) {
            statusMessage = reaction.getSenderMessage();
        } else if (delivered) {
            statusMessage = "Your letter was delivered to a stranger on Christmas.";
        } else {
            statusMessage = "Your letter has been matched and is queued for Christmas delivery.";
        }

        return new ReceiptStatusResponse(
                delivered,
                hasReaction,
                reaction,
                statusMessage,
                submission.getCreatedAt()
        );
    }

    public String normalizeAndValidateEmail(String rawEmail) {
        if (rawEmail == null) {
            throw new InvalidLetterException("Please enter a valid email address.");
        }
        String trimmed = rawEmail.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty() || trimmed.contains("\r") || trimmed.contains("\n") || trimmed.contains("..")) {
            throw new InvalidLetterException("Please enter a valid email address.");
        }
        if (!STRICT_EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidLetterException("Please enter a valid email address.");
        }
        return trimmed;
    }

    public String hashEmail(String normalizedEmail) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String salted = properties.getPrivacy().getHashSalt() + ":" + normalizedEmail;
            byte[] hash = digest.digest(salted.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    private String generateToken() {
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
