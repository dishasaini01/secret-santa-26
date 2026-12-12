package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import com.dearstranger.domain.LetterAssignment;
import com.dearstranger.domain.LetterStatus;
import com.dearstranger.domain.LetterSubmission;
import com.dearstranger.dto.MatchingSummaryResponse;
import com.dearstranger.repository.LetterAssignmentRepository;
import com.dearstranger.repository.LetterSubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchingServiceTest {

    @Mock
    private LetterSubmissionRepository submissionRepository;

    @Mock
    private LetterAssignmentRepository assignmentRepository;

    private AppProperties properties;
    private MatchingService matchingService;

    @BeforeEach
    void setUp() {
        properties = new AppProperties();
        properties.getSubmissions().setCloseAt(Instant.parse("2026-12-24T23:59:59Z"));
        Clock afterCloseClock = Clock.fixed(Instant.parse("2026-12-25T00:05:00Z"), ZoneOffset.UTC);
        matchingService = new MatchingService(submissionRepository, assignmentRepository, properties, afterCloseClock);
    }

    @Test
    void sattoloDerangementNeverProducesFixedPointsAcrossManyRuns() {
        List<String> items = List.of("A", "B", "C", "D", "E");
        Random seeded = new Random(42L);

        for (int trial = 0; trial < 200; trial++) {
            List<String> deranged = matchingService.sattoloDerangement(items, seeded);
            assertThat(deranged).hasSize(items.size());
            assertThat(new HashSet<>(deranged)).containsExactlyInAnyOrderElementsOf(items);
            for (int i = 0; i < items.size(); i++) {
                assertThat(deranged.get(i)).isNotEqualTo(items.get(i));
            }
        }
    }

    @Test
    void sattoloDerangementRejectsFewerThanTwoItems() {
        assertThatThrownBy(() -> matchingService.sattoloDerangement(List.of("OnlyOne"), new Random(1L)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void runMatchingAssignsEveryParticipantOnceWithNoSelfAssignments() {
        List<LetterSubmission> submissions = List.of(
                submissionWithId("a@example.com", "Letter from A with enough warmth for a stranger."),
                submissionWithId("b@example.com", "Letter from B with enough warmth for a stranger."),
                submissionWithId("c@example.com", "Letter from C with enough warmth for a stranger."),
                submissionWithId("d@example.com", "Letter from D with enough warmth for a stranger."),
                submissionWithId("e@example.com", "Letter from E with enough warmth for a stranger.")
        );

        when(assignmentRepository.count()).thenReturn(0L);
        when(submissionRepository.findByStatusOrderByCreatedAtAsc(LetterStatus.APPROVED))
                .thenReturn(submissions);

        MatchingSummaryResponse summary = matchingService.runMatching(false);

        assertThat(summary.eligibleParticipants()).isEqualTo(5);
        assertThat(summary.assignmentsCreated()).isEqualTo(5);
        assertThat(summary.fallbackUsed()).isFalse();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<LetterAssignment>> captor = ArgumentCaptor.forClass(List.class);
        verify(assignmentRepository).saveAll(captor.capture());

        List<LetterAssignment> saved = captor.getValue();
        assertThat(saved).hasSize(5);

        Set<UUID> senders = new HashSet<>();
        Set<UUID> recipients = new HashSet<>();
        Set<String> tokens = new HashSet<>();

        for (LetterAssignment assignment : saved) {
            UUID senderId = assignment.getSenderSubmission().getId();
            UUID recipientId = assignment.getRecipientSubmission().getId();
            assertThat(senderId).isNotEqualTo(recipientId);
            assertThat(assignment.getDeliveredContent()).isEqualTo(assignment.getSenderSubmission().getContent());
            senders.add(senderId);
            recipients.add(recipientId);
            tokens.add(assignment.getDeliveryToken());
        }

        assertThat(senders).hasSize(5);
        assertThat(recipients).hasSize(5);
        assertThat(tokens).hasSize(5);
    }

    @Test
    void runMatchingUsesFallbackWhenOnlyOneParticipantJoined() {
        LetterSubmission sole = submissionWithId("solo@example.com", "My own letter text.");

        when(assignmentRepository.count()).thenReturn(0L);
        when(submissionRepository.findByStatusOrderByCreatedAtAsc(LetterStatus.APPROVED))
                .thenReturn(List.of(sole));

        MatchingSummaryResponse summary = matchingService.runMatching(false);

        assertThat(summary.eligibleParticipants()).isEqualTo(1);
        assertThat(summary.assignmentsCreated()).isEqualTo(1);
        assertThat(summary.fallbackUsed()).isTrue();

        ArgumentCaptor<LetterAssignment> captor = ArgumentCaptor.forClass(LetterAssignment.class);
        verify(assignmentRepository).save(captor.capture());

        LetterAssignment saved = captor.getValue();
        assertThat(saved.getSenderSubmission()).isNull();
        assertThat(saved.getRecipientSubmission()).isEqualTo(sole);
        assertThat(saved.getDeliveredContent()).isNotEqualTo(sole.getContent());
        assertThat(saved.getDeliveredContent()).isEqualTo(MatchingService.LONE_PARTICIPANT_FALLBACK_LETTER);
    }

    @Test
    void runMatchingDoesNotRunBeforeSubmissionsCloseUnlessForced() {
        Clock beforeClose = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC);
        MatchingService earlyService = new MatchingService(
                submissionRepository, assignmentRepository, properties, beforeClose);

        MatchingSummaryResponse summary = earlyService.runMatching(false);

        assertThat(summary.assignmentsCreated()).isZero();
        verify(assignmentRepository, never()).save(any());
        verify(assignmentRepository, never()).saveAll(any());
    }

    @Test
    void runMatchingIsIdempotentOnceAssignmentsExist() {
        when(assignmentRepository.count()).thenReturn(5L);

        MatchingSummaryResponse summary = matchingService.runMatching(false);

        assertThat(summary.assignmentsCreated()).isZero();
        verify(submissionRepository, never()).findByStatusOrderByCreatedAtAsc(any());
    }

    private LetterSubmission submissionWithId(String email, String content) {
        LetterSubmission sub = new LetterSubmission(
                email,
                "hash-" + email,
                content,
                null,
                LetterStatus.APPROVED,
                null,
                "receipt-" + email,
                Instant.parse("2026-12-10T10:00:00Z")
        );
        try {
            var idField = LetterSubmission.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(sub, UUID.randomUUID());
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        return sub;
    }
}
