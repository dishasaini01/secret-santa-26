package com.dearstranger.repository;

import com.dearstranger.domain.LetterStatus;
import com.dearstranger.domain.LetterSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LetterSubmissionRepository extends JpaRepository<LetterSubmission, UUID> {

    boolean existsByEmailHash(String emailHash);

    List<LetterSubmission> findByStatusOrderByCreatedAtAsc(LetterStatus status);

    long countByStatus(LetterStatus status);

    Optional<LetterSubmission> findByReceiptToken(String receiptToken);
}
