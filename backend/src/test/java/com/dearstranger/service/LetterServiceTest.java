package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import com.dearstranger.domain.LetterAssignment;
import com.dearstranger.domain.LetterStatus;
import com.dearstranger.domain.LetterSubmission;
import com.dearstranger.domain.ReactionType;
import com.dearstranger.dto.ReceiptStatusResponse;
import com.dearstranger.dto.ReceivedLetterResponse;
import com.dearstranger.dto.SubmitLetterRequest;
import com.dearstranger.dto.SubmitLetterResponse;
import com.dearstranger.repository.LetterAssignmentRepository;
import com.dearstranger.repository.LetterSubmissionRepository;
import com.dearstranger.service.exception.DuplicateSubmissionException;
import com.dearstranger.service.exception.SubmissionsClosedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LetterServiceTest {

    @Mock
    private LetterSubmissionRepository submissionRepository;

    @Mock
    private LetterAssignmentRepository assignmentRepository;

    private AppProperties properties;
    private Clock fixedClock;
    private LetterService letterService;

    @BeforeEach
    void setUp() {
        properties = new AppProperties();
        properties.getSubmissions().setCloseAt(Instant.parse("2026-12-24T23:59:59Z"));
        fixedClock = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneOffset.UTC);
        letterService = new LetterService(
                submissionRepository,
                assignmentRepository,
                new ModerationService(properties),
                properties,
                fixedClock
        );
    }

    @Test
    void submitLetterSavesNormalizedSubmissionAndReturnsConfirmationCopy() {
        String letterText = "Hey stranger, I hope whatever this year brought you, you find a quiet moment to breathe and realize how far you've come.";
        when(submissionRepository.existsByEmailHash(any())).thenReturn(false);
        when(submissionRepository.countByStatus(LetterStatus.APPROVED)).thenReturn(42L);

        SubmitLetterResponse response = letterService.submitLetter(
                new SubmitLetterRequest(letterText, "  Alice@Example.COM ", "Be proud of yourself.")
        );

        assertThat(response.message()).isEqualTo(LetterService.CONFIRMATION_MESSAGE);
        assertThat(response.totalLettersWaiting()).isEqualTo(42L);
        assertThat(response.receiptToken()).isNotBlank();

        ArgumentCaptor<LetterSubmission> captor = ArgumentCaptor.forClass(LetterSubmission.class);
        verify(submissionRepository).saveAndFlush(captor.capture());

        LetterSubmission saved = captor.getValue();
        assertThat(saved.getEmail()).isEqualTo("alice@example.com");
        assertThat(saved.getNoteToSelf()).isEqualTo("Be proud of yourself.");
        assertThat(saved.getStatus()).isEqualTo(LetterStatus.APPROVED);
    }

    @Test
    void submitLetterRejectsDuplicateEmail() {
        String letterText = "Hey stranger, sending you a warm cup of peace and a reminder that better days are quietly making their way to you.";
        when(submissionRepository.existsByEmailHash(any())).thenReturn(true);

        assertThatThrownBy(() -> letterService.submitLetter(
                new SubmitLetterRequest(letterText, "alice@example.com", null)
        )).isInstanceOf(DuplicateSubmissionException.class);
    }

    @Test
    void submitLetterRejectsAfterDeadline() {
        Clock afterDeadline = Clock.fixed(Instant.parse("2026-12-25T00:00:00Z"), ZoneOffset.UTC);
        LetterService closedService = new LetterService(
                submissionRepository, assignmentRepository, new ModerationService(properties), properties, afterDeadline);

        assertThatThrownBy(() -> closedService.submitLetter(
                new SubmitLetterRequest("Long enough letter...".repeat(6), "late@example.com", null)
        )).isInstanceOf(SubmissionsClosedException.class);
    }

    @Test
    void readAndReactNeverExposeSenderEmailOrIdentity() {
        LetterSubmission sender = new LetterSubmission(
                "secret-sender@example.com", "h1", "Kind words for you.", null,
                LetterStatus.APPROVED, null, "r1", fixedClock.instant());
        LetterSubmission recipient = new LetterSubmission(
                "recipient@example.com", "h2", "Recipient own letter.", "My private reminder",
                LetterStatus.APPROVED, null, "r2", fixedClock.instant());
        LetterAssignment assignment = new LetterAssignment(
                sender, recipient, sender.getContent(), "tok-123", fixedClock.instant());

        when(assignmentRepository.findByDeliveryToken("tok-123")).thenReturn(Optional.of(assignment));

        ReceivedLetterResponse received = letterService.readLetter("tok-123");
        assertThat(received.content()).isEqualTo("Kind words for you.");
        assertThat(received.noteToSelf()).isEqualTo("My private reminder");

        letterService.reactToLetter("tok-123", ReactionType.MADE_MY_DAY);
        assertThat(assignment.getReaction()).isEqualTo(ReactionType.MADE_MY_DAY);

        when(submissionRepository.findByReceiptToken("r1")).thenReturn(Optional.of(sender));
        when(assignmentRepository.findBySenderSubmissionId(any())).thenReturn(Optional.of(assignment));

        ReceiptStatusResponse receipt = letterService.getReceiptStatus("r1");
        assertThat(receipt.hasReaction()).isTrue();
        assertThat(receipt.statusMessage()).contains("Your words made someone's Christmas a little better.");
    }
}
