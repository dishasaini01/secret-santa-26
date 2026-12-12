package com.dearstranger.repository;

import com.dearstranger.domain.DeliveryStatus;
import com.dearstranger.domain.LetterAssignment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LetterAssignmentRepository extends JpaRepository<LetterAssignment, UUID> {

    @EntityGraph(attributePaths = {"recipientSubmission"})
    Optional<LetterAssignment> findByDeliveryToken(String deliveryToken);

    Optional<LetterAssignment> findBySenderSubmissionId(UUID senderSubmissionId);

    @EntityGraph(attributePaths = {"recipientSubmission"})
    List<LetterAssignment> findByDeliveryStatusInAndRetryCountLessThanOrderByAssignedAtAsc(
            Collection<DeliveryStatus> statuses,
            int maxRetries,
            Pageable pageable
    );

    long countByReactionIsNotNull();
}
