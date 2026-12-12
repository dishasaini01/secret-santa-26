package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import com.dearstranger.domain.LetterAssignment;
import com.dearstranger.domain.LetterStatus;
import com.dearstranger.domain.LetterSubmission;
import com.dearstranger.dto.MatchingSummaryResponse;
import com.dearstranger.repository.LetterAssignmentRepository;
import com.dearstranger.repository.LetterSubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Matches approved Christmas letters using Sattolo's single-cycle derangement algorithm,
 * ensuring every participant sends once, receives once, and never receives their own letter.
 */
@Service
public class MatchingService {

    private static final Logger log = LoggerFactory.getLogger(MatchingService.class);

    static final String LONE_PARTICIPANT_FALLBACK_LETTER = """
            Dear stranger,

            Even in a quiet winter where fewer voices crossed paths, someone out there paused to wish you warmth, peace, and a gentle close to the year. Whatever this season holds for you, may you carry a little extra kindness into the days ahead — including toward yourself.

            Merry Christmas, from a fellow human rooting for you.""";

    private final LetterSubmissionRepository submissionRepository;
    private final LetterAssignmentRepository assignmentRepository;
    private final AppProperties properties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    public MatchingService(
            LetterSubmissionRepository submissionRepository,
            LetterAssignmentRepository assignmentRepository,
            AppProperties properties,
            Clock clock
    ) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public MatchingSummaryResponse runMatching(boolean forceBeforeClose) {
        Instant now = clock.instant();
        if (!forceBeforeClose && now.isBefore(properties.getSubmissions().getCloseAt())) {
            return new MatchingSummaryResponse(
                    0,
                    0,
                    false,
                    "Submissions are still open; matching will run after submissions close."
            );
        }

        if (assignmentRepository.count() > 0) {
            return new MatchingSummaryResponse(
                    0,
                    0,
                    false,
                    "Matching has already been completed for this season."
            );
        }

        List<LetterSubmission> eligible = submissionRepository.findByStatusOrderByCreatedAtAsc(LetterStatus.APPROVED);
        int count = eligible.size();

        if (count == 0) {
            log.info("No eligible letter submissions found for matching.");
            return new MatchingSummaryResponse(0, 0, false, "No eligible submissions to match.");
        }

        if (count == 1) {
            // Never assign a sole participant their own letter; deliver a curated community note instead.
            LetterSubmission soleParticipant = eligible.getFirst();
            LetterAssignment fallbackAssignment = new LetterAssignment(
                    null,
                    soleParticipant,
                    LONE_PARTICIPANT_FALLBACK_LETTER,
                    generateToken(),
                    now
            );
            assignmentRepository.save(fallbackAssignment);
            log.info("Single participant fallback assignment created.");
            return new MatchingSummaryResponse(
                    1,
                    1,
                    true,
                    "Only 1 participant joined; delivered a community kindness fallback so they never receive their own letter."
            );
        }

        List<LetterSubmission> recipients = sattoloDerangement(eligible, secureRandom);
        List<LetterAssignment> assignments = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            LetterSubmission sender = eligible.get(i);
            LetterSubmission recipient = recipients.get(i);
            if (sender.getId() != null && sender.getId().equals(recipient.getId())) {
                throw new IllegalStateException("Derangement invariant violated: fixed point detected.");
            }
            assignments.add(new LetterAssignment(
                    sender,
                    recipient,
                    sender.getContent(),
                    generateToken(),
                    now
            ));
        }

        assignmentRepository.saveAll(assignments);
        log.info("Created {} anonymous letter assignments via Sattolo derangement.", assignments.size());
        return new MatchingSummaryResponse(
                count,
                assignments.size(),
                false,
                "Successfully matched " + count + " letters with zero self-assignments."
        );
    }

    /**
     * Generates a single-cycle derangement using Sattolo's algorithm.
     * Guarantees no element remains at its original index when {@code items.size() >= 2}.
     */
    public <T> List<T> sattoloDerangement(List<T> items, RandomGenerator random) {
        if (items.size() < 2) {
            throw new IllegalArgumentException("Sattolo derangement requires at least 2 items.");
        }
        List<T> result = new ArrayList<>(items);
        for (int i = result.size() - 1; i > 0; i--) {
            int j = random.nextInt(i); // strictly < i so every element moves
            T temp = result.get(i);
            result.set(i, result.get(j));
            result.set(j, temp);
        }
        return result;
    }

    private String generateToken() {
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
