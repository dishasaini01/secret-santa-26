package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import com.dearstranger.repository.LetterAssignmentRepository;
import com.dearstranger.repository.LetterSubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/**
 * Enforces the project's privacy promise by permanently deleting email addresses,
 * letters, and assignments once the seasonal retention period ends.
 */
@Service
public class DataRetentionService {

    private static final Logger log = LoggerFactory.getLogger(DataRetentionService.class);

    private final LetterAssignmentRepository assignmentRepository;
    private final LetterSubmissionRepository submissionRepository;
    private final AppProperties properties;
    private final Clock clock;

    public DataRetentionService(
            LetterAssignmentRepository assignmentRepository,
            LetterSubmissionRepository submissionRepository,
            AppProperties properties,
            Clock clock
    ) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public PurgeResult purgeExpiredData(boolean force) {
        Instant now = clock.instant();
        if (!force && now.isBefore(properties.getRetention().getDeleteAt())) {
            return new PurgeResult(false, 0, 0);
        }

        long assignmentsDeleted = assignmentRepository.count();
        long submissionsDeleted = submissionRepository.count();

        if (assignmentsDeleted == 0 && submissionsDeleted == 0) {
            return new PurgeResult(true, 0, 0);
        }

        // Delete assignments first because of foreign key references to submissions
        assignmentRepository.deleteAllInBatch();
        submissionRepository.deleteAllInBatch();

        log.info("Seasonal data retention purge complete: deleted {} assignments and {} submissions.",
                assignmentsDeleted, submissionsDeleted);
        return new PurgeResult(true, submissionsDeleted, assignmentsDeleted);
    }

    public record PurgeResult(boolean executed, long submissionsDeleted, long assignmentsDeleted) {
    }
}
