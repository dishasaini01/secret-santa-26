package com.dearstranger.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "letter_submissions",
        indexes = {
                @Index(name = "idx_letter_submissions_status", columnList = "status"),
                @Index(name = "idx_letter_submissions_created_at", columnList = "created_at")
        }
)
public class LetterSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "email", nullable = false, length = 320)
    private String email;

    @Column(name = "email_hash", nullable = false, unique = true, length = 64)
    private String emailHash;

    @Column(name = "content", nullable = false, length = 1000)
    private String content;

    @Column(name = "note_to_self", length = 500)
    private String noteToSelf;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private LetterStatus status;

    @Column(name = "moderation_reason", length = 255)
    private String moderationReason;

    @Column(name = "receipt_token", nullable = false, unique = true, length = 64)
    private String receiptToken;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected LetterSubmission() {
    }

    public LetterSubmission(
            String email,
            String emailHash,
            String content,
            String noteToSelf,
            LetterStatus status,
            String moderationReason,
            String receiptToken,
            Instant createdAt
    ) {
        this.email = email;
        this.emailHash = emailHash;
        this.content = content;
        this.noteToSelf = noteToSelf;
        this.status = status;
        this.moderationReason = moderationReason;
        this.receiptToken = receiptToken;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getEmailHash() {
        return emailHash;
    }

    public String getContent() {
        return content;
    }

    public String getNoteToSelf() {
        return noteToSelf;
    }

    public LetterStatus getStatus() {
        return status;
    }

    public String getModerationReason() {
        return moderationReason;
    }

    public String getReceiptToken() {
        return receiptToken;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
