package com.dearstranger.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "letter_assignments",
        indexes = {
                @Index(name = "idx_letter_assignments_delivery_status", columnList = "delivery_status"),
                @Index(name = "idx_letter_assignments_delivery_token", columnList = "delivery_token")
        }
)
public class LetterAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_submission_id", unique = true)
    private LetterSubmission senderSubmission;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_submission_id", nullable = false, unique = true)
    private LetterSubmission recipientSubmission;

    @Column(name = "delivered_content", nullable = false, length = 1000)
    private String deliveredContent;

    @Column(name = "delivery_token", nullable = false, unique = true, length = 64)
    private String deliveryToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false, length = 20)
    private DeliveryStatus deliveryStatus;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "opened_at")
    private Instant openedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "reaction", length = 30)
    private ReactionType reaction;

    @Column(name = "reacted_at")
    private Instant reactedAt;

    protected LetterAssignment() {
    }

    public LetterAssignment(
            LetterSubmission senderSubmission,
            LetterSubmission recipientSubmission,
            String deliveredContent,
            String deliveryToken,
            Instant assignedAt
    ) {
        if (senderSubmission != null && senderSubmission.getId() != null
                && senderSubmission.getId().equals(recipientSubmission.getId())) {
            throw new IllegalArgumentException("A participant cannot be assigned their own letter");
        }
        this.senderSubmission = senderSubmission;
        this.recipientSubmission = recipientSubmission;
        this.deliveredContent = deliveredContent;
        this.deliveryToken = deliveryToken;
        this.deliveryStatus = DeliveryStatus.PENDING;
        this.retryCount = 0;
        this.assignedAt = assignedAt;
    }

    public UUID getId() {
        return id;
    }

    public LetterSubmission getSenderSubmission() {
        return senderSubmission;
    }

    public LetterSubmission getRecipientSubmission() {
        return recipientSubmission;
    }

    public String getDeliveredContent() {
        return deliveredContent;
    }

    public String getDeliveryToken() {
        return deliveryToken;
    }

    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public String getLastError() {
        return lastError;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public ReactionType getReaction() {
        return reaction;
    }

    public Instant getReactedAt() {
        return reactedAt;
    }

    public void markSent(Instant sentAt) {
        this.deliveryStatus = DeliveryStatus.SENT;
        this.sentAt = sentAt;
        this.lastError = null;
    }

    public void markFailed(String error) {
        this.deliveryStatus = DeliveryStatus.FAILED;
        this.retryCount += 1;
        this.lastError = error != null && error.length() > 500 ? error.substring(0, 500) : error;
    }

    public void markOpened(Instant openedAt) {
        if (this.openedAt == null) {
            this.openedAt = openedAt;
        }
    }

    public void recordReaction(ReactionType reaction, Instant reactedAt) {
        this.reaction = reaction;
        this.reactedAt = reactedAt;
    }
}
